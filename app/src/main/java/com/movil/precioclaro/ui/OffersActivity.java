package com.movil.precioclaro.ui;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.movil.precioclaro.R;
import com.movil.precioclaro.api.ApiDtos;
import com.movil.precioclaro.auth.SessionStore;
import com.movil.precioclaro.data.dao.AppDao;
import com.movil.precioclaro.data.db.AppDatabase;
import com.movil.precioclaro.data.entity.ProductEntity;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OffersActivity extends AppCompatActivity {
    private PriceClaroRepository repository;
    private AppDao dao;
    private SessionStore session;
    private List<ProductEntity> productList = new ArrayList<>();
    private ProductEntity selectedProduct = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offers);

        session = new SessionStore(this);
        repository = new PriceClaroRepository(getApplication());
        dao = AppDatabase.get(getApplication()).dao();

        findViewById(R.id.back).setOnClickListener(v -> finish());

        String role = session.role();
        if ("staff".equals(role)) {
            findViewById(R.id.restricted_notice).setVisibility(View.VISIBLE);
            findViewById(R.id.offer_form_card).setVisibility(View.GONE);
            findViewById(R.id.offer_preview_card).setVisibility(View.GONE);
        } else {
            setupForm();
        }

        observeProducts();
    }

    private void setupForm() {
        Spinner spinner = findViewById(R.id.product_spinner);
        TextView regularPriceText = findViewById(R.id.regular_price_text);
        TextView marginText = findViewById(R.id.margin_text);
        EditText promoInput = findViewById(R.id.promo_price_input);
        EditText startDateInput = findViewById(R.id.start_date);
        EditText endDateInput = findViewById(R.id.end_date);
        Button btnApply = findViewById(R.id.btn_apply_promo);
        Button btnRemove = findViewById(R.id.btn_remove_promo);
        Button btnSharePreview = findViewById(R.id.btn_share_preview);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < productList.size()) {
                    selectedProduct = productList.get(position);
                    regularPriceText.setText("Precio Regular: Bs. " + String.format(Locale.getDefault(), "%.2f", selectedProduct.price));
                    marginText.setText("Margen: " + String.format(Locale.getDefault(), "%.1f%%", selectedProduct.margin));

                    if (selectedProduct.promotionalPrice > 0) {
                        promoInput.setText(String.valueOf(selectedProduct.promotionalPrice));
                    } else {
                        promoInput.setText("");
                    }
                    updatePreview();
                }
            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                updatePreview();
            }
            @Override public void afterTextChanged(Editable s) {}
        };

        promoInput.addTextChangedListener(watcher);
        startDateInput.addTextChangedListener(watcher);
        endDateInput.addTextChangedListener(watcher);

        btnSharePreview.setOnClickListener(v -> {
            View bannerView = findViewById(R.id.banner_render_area);
            if (bannerView != null) {
                shareBannerImage(bannerView, selectedProduct);
            }
        });

        btnApply.setOnClickListener(v -> {
            if (selectedProduct == null || selectedProduct.remoteId == null) {
                Toast.makeText(this, "Selecciona un producto sincronizado", Toast.LENGTH_SHORT).show();
                return;
            }

            String promoStr = promoInput.getText().toString().trim();
            if (promoStr.isEmpty()) {
                Toast.makeText(this, "Ingresa un precio promocional válido", Toast.LENGTH_SHORT).show();
                return;
            }

            double promoPrice = Double.parseDouble(promoStr);
            if (promoPrice <= 0 || promoPrice >= selectedProduct.price) {
                Toast.makeText(this, "El precio en oferta debe ser mayor a cero y menor al precio regular", Toast.LENGTH_LONG).show();
                return;
            }

            String start = startDateInput.getText().toString().trim();
            String end = endDateInput.getText().toString().trim();

            btnApply.setEnabled(false);
            repository.updatePromotion(selectedProduct.remoteId, promoPrice, start.isEmpty() ? null : start, end.isEmpty() ? null : end, new Callback<ApiDtos.ProductDto>() {
                @Override
                public void onResponse(Call<ApiDtos.ProductDto> call, Response<ApiDtos.ProductDto> response) {
                    btnApply.setEnabled(true);
                    if (response.isSuccessful()) {
                        Toast.makeText(OffersActivity.this, "Promoción aplicada exitosamente", Toast.LENGTH_SHORT).show();
                        Executors.newSingleThreadExecutor().execute(() -> {
                            selectedProduct.promotionalPrice = promoPrice;
                            dao.upsertProduct(selectedProduct);
                        });
                    } else {
                        Toast.makeText(OffersActivity.this, "Error API " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ApiDtos.ProductDto> call, Throwable t) {
                    btnApply.setEnabled(true);
                    Toast.makeText(OffersActivity.this, "Error de red al aplicar oferta", Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnRemove.setOnClickListener(v -> {
            if (selectedProduct == null || selectedProduct.remoteId == null) return;

            btnRemove.setEnabled(false);
            repository.updatePromotion(selectedProduct.remoteId, 0.0, null, null, new Callback<ApiDtos.ProductDto>() {
                @Override
                public void onResponse(Call<ApiDtos.ProductDto> call, Response<ApiDtos.ProductDto> response) {
                    btnRemove.setEnabled(true);
                    if (response.isSuccessful()) {
                        Toast.makeText(OffersActivity.this, "Promoción retirada", Toast.LENGTH_SHORT).show();
                        Executors.newSingleThreadExecutor().execute(() -> {
                            selectedProduct.promotionalPrice = 0.0;
                            dao.upsertProduct(selectedProduct);
                        });
                    }
                }

                @Override
                public void onFailure(Call<ApiDtos.ProductDto> call, Throwable t) {
                    btnRemove.setEnabled(true);
                    Toast.makeText(OffersActivity.this, "Error de red", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void updatePreview() {
        if (selectedProduct == null) return;

        TextView previewTitle = findViewById(R.id.preview_offer_title);
        TextView previewRegPrice = findViewById(R.id.preview_regular_price);
        TextView previewPromoPrice = findViewById(R.id.preview_promo_price);
        TextView previewDates = findViewById(R.id.preview_date_range);
        ImageView previewImg = findViewById(R.id.preview_product_image);

        EditText promoInput = findViewById(R.id.promo_price_input);
        EditText startDateInput = findViewById(R.id.start_date);
        EditText endDateInput = findViewById(R.id.end_date);

        if (previewImg != null) {
            if (selectedProduct.image != null && !selectedProduct.image.trim().isEmpty()) {
                previewImg.setVisibility(View.VISIBLE);
                com.movil.precioclaro.utils.ImageUtils.loadImage(previewImg, selectedProduct.image);
            } else {
                previewImg.setVisibility(View.GONE);
            }
        }

        if (previewTitle != null) previewTitle.setText(selectedProduct.name != null ? selectedProduct.name : "Producto");

        if (previewRegPrice != null) {
            previewRegPrice.setText("Precio Regular: Bs. " + String.format(Locale.getDefault(), "%.2f", selectedProduct.price));
            previewRegPrice.setPaintFlags(previewRegPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        }

        String promoStr = promoInput.getText().toString().trim();
        double pVal = 0.0;
        try {
            pVal = promoStr.isEmpty() ? selectedProduct.promotionalPrice : Double.parseDouble(promoStr);
        } catch (Exception ignored) {}
        if (pVal <= 0) pVal = selectedProduct.price * 0.85;

        if (previewPromoPrice != null) {
            previewPromoPrice.setText("¡OFERTA: Bs. " + String.format(Locale.getDefault(), "%.2f", pVal) + "!");
        }

        String start = startDateInput.getText().toString().trim();
        String end = endDateInput.getText().toString().trim();
        if (previewDates != null) {
            if (!start.isEmpty() || !end.isEmpty()) {
                previewDates.setText("Válido del " + (start.isEmpty() ? "hoy" : start) + " al " + (end.isEmpty() ? "agotar stock" : end));
            } else {
                previewDates.setText("Válido hasta agotar stock");
            }
        }
    }

    private void shareBannerImage(View bannerView, ProductEntity p) {
        if (p == null) {
            Toast.makeText(this, "Selecciona un producto para compartir", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int w = bannerView.getWidth() > 0 ? bannerView.getWidth() : 800;
            int h = bannerView.getHeight() > 0 ? bannerView.getHeight() : 400;

            Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            canvas.drawColor(Color.parseColor("#7046A6"));
            bannerView.draw(canvas);

            File cachePath = new File(getCacheDir(), "images");
            if (!cachePath.exists()) {
                boolean created = cachePath.mkdirs();
            }
            File file = new File(cachePath, "oferta_" + p.id + ".png");
            FileOutputStream stream = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            stream.close();

            Uri contentUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
            if (contentUri != null) {
                Intent shareIntent = new Intent();
                shareIntent.setAction(Intent.ACTION_SEND);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                shareIntent.setDataAndType(contentUri, getContentResolver().getType(contentUri));
                shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
                shareIntent.putExtra(Intent.EXTRA_TEXT, "¡Oferta Especial Precio Claro! " + p.name + " a solo Bs. " + String.format(Locale.getDefault(), "%.2f", p.promotionalPrice > 0 ? p.promotionalPrice : p.price));
                startActivity(Intent.createChooser(shareIntent, "Compartir Arte Promocional"));
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error al generar imagen de la oferta", Toast.LENGTH_SHORT).show();
        }
    }

    private void observeProducts() {
        Spinner spinner = findViewById(R.id.product_spinner);
        LinearLayout list = findViewById(R.id.offers_list);

        repository.allProducts().observe(this, products -> {
            if (products == null) return;
            productList = products;

            List<String> names = new ArrayList<>();
            for (ProductEntity p : products) {
                names.add(p.name != null ? p.name : "Producto #" + p.id);
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            if (spinner != null) spinner.setAdapter(adapter);

            if (list != null) {
                list.removeAllViews();
                int promoCount = 0;
                for (ProductEntity p : products) {
                    if (p.promotionalPrice > 0) {
                        promoCount++;
                        LinearLayout card = new LinearLayout(this);
                        card.setOrientation(LinearLayout.VERTICAL);
                        card.setBackgroundResource(R.drawable.bg_card);
                        card.setPadding(32, 24, 32, 24);
                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
                        params.setMargins(0, 0, 0, 16);
                        card.setLayoutParams(params);

                        TextView title = new TextView(this);
                        title.setText(p.name + "  •  Bs. " + String.format(Locale.getDefault(), "%.2f", p.promotionalPrice));
                        title.setTextSize(15);
                        title.setTypeface(null, android.graphics.Typeface.BOLD);
                        title.setTextColor(getResources().getColor(R.color.green, getTheme()));
                        card.addView(title);

                        TextView sub = new TextView(this);
                        sub.setText("Precio regular: Bs. " + String.format(Locale.getDefault(), "%.2f", p.price) + "  •  Ahorro: Bs. " + String.format(Locale.getDefault(), "%.2f", p.price - p.promotionalPrice));
                        sub.setTextColor(getResources().getColor(R.color.muted, getTheme()));
                        card.addView(sub);

                        Button btnShare = new Button(this);
                        btnShare.setText("Compartir Arte Promocional");
                        btnShare.setTextSize(12);
                        btnShare.setBackgroundResource(R.drawable.bg_button_secondary);
                        btnShare.setTextColor(getResources().getColor(R.color.purple, getTheme()));
                        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(-1, dpToPx(38));
                        btnParams.setMargins(0, dpToPx(12), 0, 0);
                        btnShare.setLayoutParams(btnParams);

                        btnShare.setOnClickListener(v -> shareBannerImage(card, p));
                        card.addView(btnShare);

                        list.addView(card);
                    }
                }

                if (promoCount == 0) {
                    TextView empty = new TextView(this);
                    empty.setText("No hay productos con ofertas activas actualmente.");
                    empty.setTextColor(getResources().getColor(R.color.muted, getTheme()));
                    empty.setPadding(0, 16, 0, 16);
                    list.addView(empty);
                }
            }
        });
    }

    private int dpToPx(int dp) {
        return (int) android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }
}
