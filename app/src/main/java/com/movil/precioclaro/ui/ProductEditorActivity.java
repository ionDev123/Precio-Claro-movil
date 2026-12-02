package com.movil.precioclaro.ui;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.movil.precioclaro.R;
import com.movil.precioclaro.api.ApiDtos;
import com.movil.precioclaro.data.dao.AppDao;
import com.movil.precioclaro.data.db.AppDatabase;
import com.movil.precioclaro.data.entity.CategoryEntity;
import com.movil.precioclaro.data.entity.ProductEntity;
import com.movil.precioclaro.data.entity.SupplierEntity;
import com.movil.precioclaro.data.repository.PriceClaroRepository;
import com.movil.precioclaro.utils.ImageUtils;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductEditorActivity extends AppCompatActivity {
    private AppDao dao;
    private PriceClaroRepository repository;
    private ProductEntity existingProduct = null;
    private String selectedImageBase64 = null;

    private ActivityResultLauncher<String> imagePickerLauncher;
    private ActivityResultLauncher<Intent> barcodeLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_editor);

        dao = AppDatabase.get(getApplication()).dao();
        repository = new PriceClaroRepository(getApplication());

        setupLaunchers();
        setupForm();
        loadDatabaseSpinners();
        loadExistingProductData();
    }

    private void setupLaunchers() {
        // Image Picker Launcher
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        processSelectedImageUri(uri);
                    }
                }
        );

        // Barcode Scanner Launcher
        barcodeLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String scannedCode = result.getData().getStringExtra("barcode_result");
                        if (scannedCode != null && !scannedCode.trim().isEmpty()) {
                            EditText barcode = findViewById(R.id.barcode);
                            barcode.setText(scannedCode.trim());
                            Toast.makeText(this, "Código asignado: " + scannedCode, Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
    }

    private void setupForm() {
        findViewById(R.id.back).setOnClickListener(v -> finish());

        Button btnPickImage = findViewById(R.id.btn_pick_image);
        Button btnScanBarcode = findViewById(R.id.btn_scan_barcode);

        btnPickImage.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));
        btnScanBarcode.setOnClickListener(v -> barcodeLauncher.launch(new Intent(this, BarcodeScanActivity.class)));

        EditText cost = findViewById(R.id.cost);
        EditText price = findViewById(R.id.price);
        EditText margin = findViewById(R.id.margin);

        TextWatcher marginWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                try {
                    double c = Double.parseDouble(cost.getText().toString().trim());
                    double p = Double.parseDouble(price.getText().toString().trim());
                    if (c > 0) {
                        double m = ((p - c) / c) * 100.0;
                        margin.setText(String.format(Locale.US, "%.2f", m));
                    }
                } catch (Exception ignored) {}
            }
            @Override public void afterTextChanged(Editable s) {}
        };

        cost.addTextChangedListener(marginWatcher);
        price.addTextChangedListener(marginWatcher);

        SwitchCompat switchExpiration = findViewById(R.id.switch_expiration);
        EditText expirationDate = findViewById(R.id.expiration_date);

        switchExpiration.setOnCheckedChangeListener((buttonView, isChecked) -> {
            expirationDate.setVisibility(isChecked ? View.VISIBLE : View.GONE);
            if (isChecked) {
                expirationDate.requestFocus();
            }
        });

        setupFocusAutoScroll();

        findViewById(R.id.save).setOnClickListener(this::onSaveClicked);
    }

    private void setupFocusAutoScroll() {
        android.widget.ScrollView scrollView = findViewById(R.id.editor_scroll_view);
        if (scrollView == null) return;

        View.OnFocusChangeListener focusListener = (v, hasFocus) -> {
            if (hasFocus) {
                scrollView.postDelayed(() -> {
                    int[] location = new int[2];
                    v.getLocationOnScreen(location);
                    scrollView.smoothScrollBy(0, location[1] - 300);
                }, 250);
            }
        };

        int[] ids = new int[]{R.id.name, R.id.barcode, R.id.cost, R.id.price, R.id.margin, R.id.stock, R.id.minimum, R.id.expiration_date};
        for (int id : ids) {
            View view = findViewById(id);
            if (view != null) {
                view.setOnFocusChangeListener(focusListener);
            }
        }
    }

    private void processSelectedImageUri(Uri uri) {
        ImageView imagePreview = findViewById(R.id.image_preview);

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                InputStream input = getContentResolver().openInputStream(uri);
                Bitmap bitmap = BitmapFactory.decodeStream(input);
                if (bitmap != null) {
                    Bitmap resized = resizeBitmap(bitmap, 600);
                    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                    resized.compress(Bitmap.CompressFormat.JPEG, 80, outputStream);
                    byte[] bytes = outputStream.toByteArray();
                    selectedImageBase64 = "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP);

                    runOnUiThread(() -> {
                        imagePreview.setImageBitmap(resized);
                        imagePreview.setVisibility(View.VISIBLE);
                        Toast.makeText(this, "Imagen cargada correctamente", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error al procesar la imagen seleccionada", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private Bitmap resizeBitmap(Bitmap image, int maxSize) {
        int width = image.getWidth();
        int height = image.getHeight();
        float bitmapRatio = (float) width / (float) height;
        if (bitmapRatio > 1) {
            width = maxSize;
            height = (int) (width / bitmapRatio);
        } else {
            height = maxSize;
            width = (int) (height * bitmapRatio);
        }
        return Bitmap.createScaledBitmap(image, width, height, true);
    }

    private void loadDatabaseSpinners() {
        Spinner catSpinner = findViewById(R.id.category_spinner);
        Spinner suppSpinner = findViewById(R.id.supplier_spinner);

        dao.categories().observe(this, categories -> {
            List<String> names = new ArrayList<>();
            if (categories != null && !categories.isEmpty()) {
                for (CategoryEntity c : categories) {
                    if (c != null && c.name != null && !c.name.trim().isEmpty()) {
                        names.add(c.name.trim());
                    }
                }
            }
            if (names.isEmpty()) names.add("General");

            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            if (catSpinner != null) catSpinner.setAdapter(adapter);

            if (existingProduct != null && existingProduct.category != null && catSpinner != null) {
                int pos = names.indexOf(existingProduct.category.trim());
                if (pos >= 0) catSpinner.setSelection(pos);
            }
        });

        dao.suppliers().observe(this, suppliers -> {
            List<String> names = new ArrayList<>();
            if (suppliers != null && !suppliers.isEmpty()) {
                for (SupplierEntity s : suppliers) {
                    if (s != null && s.name != null && !s.name.trim().isEmpty()) {
                        names.add(s.name.trim());
                    }
                }
            }
            if (names.isEmpty()) names.add("General");

            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            if (suppSpinner != null) suppSpinner.setAdapter(adapter);

            if (existingProduct != null && existingProduct.supplier != null && suppSpinner != null) {
                int pos = names.indexOf(existingProduct.supplier.trim());
                if (pos >= 0) suppSpinner.setSelection(pos);
            }
        });
    }

    private void loadExistingProductData() {
        int localId = getIntent().getIntExtra("product_id", 0);
        int remoteId = getIntent().getIntExtra("remote_id", 0);

        Executors.newSingleThreadExecutor().execute(() -> {
            if (remoteId > 0) {
                existingProduct = dao.productByRemoteId(remoteId);
            }
            if (existingProduct == null && localId > 0) {
                for (ProductEntity p : dao.products().getValue() != null ? dao.products().getValue() : java.util.Collections.<ProductEntity>emptyList()) {
                    if (p.id == localId) { existingProduct = p; break; }
                }
            }

            if (existingProduct != null) {
                runOnUiThread(this::populateFormWithExistingData);
            }
        });
    }

    private void populateFormWithExistingData() {
        if (existingProduct == null) return;

        EditText name = findViewById(R.id.name);
        ImageView imagePreview = findViewById(R.id.image_preview);
        EditText barcode = findViewById(R.id.barcode);
        EditText cost = findViewById(R.id.cost);
        EditText price = findViewById(R.id.price);
        EditText margin = findViewById(R.id.margin);
        EditText stock = findViewById(R.id.stock);
        EditText minimum = findViewById(R.id.minimum);
        SwitchCompat switchExpiration = findViewById(R.id.switch_expiration);
        EditText expirationDate = findViewById(R.id.expiration_date);

        name.setText(existingProduct.name != null ? existingProduct.name : "");
        if (existingProduct.image != null) {
            ImageUtils.loadImage(imagePreview, existingProduct.image);
        }
        barcode.setText(existingProduct.barcode != null ? existingProduct.barcode : "");
        cost.setText(String.valueOf(existingProduct.averageCost));
        price.setText(String.valueOf(existingProduct.price));
        margin.setText(String.valueOf(existingProduct.margin));
        stock.setText(String.valueOf(existingProduct.stock));
        minimum.setText(String.valueOf(existingProduct.minimumStock));

        if (existingProduct.hasExpiration) {
            switchExpiration.setChecked(true);
            expirationDate.setVisibility(View.VISIBLE);
            expirationDate.setText(existingProduct.expirationDate != null ? existingProduct.expirationDate : "");
        }
    }

    private void onSaveClicked(View view) {
        EditText name = findViewById(R.id.name);
        EditText barcode = findViewById(R.id.barcode);
        Spinner categorySpinner = findViewById(R.id.category_spinner);
        Spinner supplierSpinner = findViewById(R.id.supplier_spinner);
        EditText cost = findViewById(R.id.cost);
        EditText price = findViewById(R.id.price);
        EditText margin = findViewById(R.id.margin);
        EditText stock = findViewById(R.id.stock);
        EditText minimum = findViewById(R.id.minimum);
        SwitchCompat switchExpiration = findViewById(R.id.switch_expiration);
        EditText expirationDate = findViewById(R.id.expiration_date);

        String nameStr = name.getText().toString().trim();
        String barcodeStr = barcode.getText().toString().trim();

        if (nameStr.isEmpty()) {
            Toast.makeText(this, "El nombre del producto es obligatorio", Toast.LENGTH_SHORT).show();
            return;
        }

        if (barcodeStr.isEmpty()) {
            Toast.makeText(this, "El código de barras es obligatorio", Toast.LENGTH_SHORT).show();
            return;
        }

        // Category selection from DB
        String categoryStr = "General";
        if (categorySpinner != null && categorySpinner.getSelectedItem() != null) {
            categoryStr = categorySpinner.getSelectedItem().toString();
        }

        // Supplier selection from DB
        String supplierStr = "General";
        if (supplierSpinner != null && supplierSpinner.getSelectedItem() != null) {
            supplierStr = supplierSpinner.getSelectedItem().toString();
        }

        // Auto-calculate Lote by current date
        String autoLot = "LOTE-" + new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());

        try {
            double costoVal = Double.parseDouble(cost.getText().toString().trim());
            double precioVal = Double.parseDouble(price.getText().toString().trim());
            double margenVal = margin.getText().toString().trim().isEmpty() ? (((precioVal - costoVal) / costoVal) * 100) : Double.parseDouble(margin.getText().toString().trim());
            int stockVal = Integer.parseInt(stock.getText().toString().trim());
            int minimoVal = Integer.parseInt(minimum.getText().toString().trim());

            if (precioVal < costoVal) {
                Toast.makeText(this, "El precio de venta debe ser mayor o igual al costo promedio", Toast.LENGTH_LONG).show();
                return;
            }

            Map<String, Object> request = new HashMap<>();
            request.put("nombre", nameStr);
            request.put("codigoBarras", barcodeStr);
            request.put("categoria", categoryStr);
            request.put("proveedor", supplierStr);
            request.put("costoPromedio", costoVal);
            request.put("precio", precioVal);
            request.put("margen", margenVal);
            request.put("stock", stockVal);
            request.put("stockMinimo", minimoVal);
            request.put("lote", autoLot);

            // Image assignment
            if (selectedImageBase64 != null && !selectedImageBase64.isEmpty()) {
                request.put("imagen", selectedImageBase64);
            } else if (existingProduct != null && existingProduct.image != null) {
                request.put("imagen", existingProduct.image);
            }

            // Expiration assignment
            if (switchExpiration.isChecked()) {
                request.put("tieneVencimiento", true);
                request.put("fechaVencimiento", expirationDate.getText().toString().trim());
            } else {
                request.put("tieneVencimiento", false);
            }

            Button saveBtn = (Button) view;
            saveBtn.setEnabled(false);

            Callback<ApiDtos.ProductDto> callback = new Callback<ApiDtos.ProductDto>() {
                @Override
                public void onResponse(Call<ApiDtos.ProductDto> call, Response<ApiDtos.ProductDto> response) {
                    saveBtn.setEnabled(true);
                    if (!response.isSuccessful() || response.body() == null) {
                        Toast.makeText(ProductEditorActivity.this, "Error al guardar el producto (" + response.code() + ")", Toast.LENGTH_LONG).show();
                        return;
                    }
                    Toast.makeText(ProductEditorActivity.this, "Producto guardado y confirmado por el servidor", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onFailure(Call<ApiDtos.ProductDto> call, Throwable t) {
                    saveBtn.setEnabled(true);
                    Toast.makeText(ProductEditorActivity.this, "Sin conexión. No se confirmó el producto en el servidor", Toast.LENGTH_LONG).show();
                }
            };

            int remoteId = (existingProduct != null && existingProduct.remoteId != null) ? existingProduct.remoteId : getIntent().getIntExtra("remote_id", 0);
            if (remoteId > 0) {
                repository.updateProduct(remoteId, request, callback);
            } else {
                repository.createProduct(request, callback);
            }

        } catch (Exception e) {
            Toast.makeText(this, "Completa correctamente los campos obligatorios (*)", Toast.LENGTH_LONG).show();
        }
    }
}
