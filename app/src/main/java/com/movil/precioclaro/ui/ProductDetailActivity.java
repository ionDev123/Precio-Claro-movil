package com.movil.precioclaro.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.movil.precioclaro.R;
import com.movil.precioclaro.auth.SessionStore;
import com.movil.precioclaro.data.dao.AppDao;
import com.movil.precioclaro.data.db.AppDatabase;
import com.movil.precioclaro.data.entity.MovementEntity;
import com.movil.precioclaro.data.entity.ProductEntity;
import com.movil.precioclaro.data.repository.PriceClaroRepository;
import com.movil.precioclaro.utils.ImageUtils;

import java.util.List;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductDetailActivity extends AppCompatActivity {
    private PriceClaroRepository repository;
    private AppDao dao;
    private ProductEntity product;
    private int remoteId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        repository = new PriceClaroRepository(getApplication());
        dao = AppDatabase.get(getApplication()).dao();

        int localId = getIntent().getIntExtra("product_id", 0);
        remoteId = getIntent().getIntExtra("remote_id", 0);

        findViewById(R.id.back).setOnClickListener(v -> finish());

        Executors.newSingleThreadExecutor().execute(() -> {
            if (localId > 0) {
                // Fetch from Room DB
                for (ProductEntity p : dao.products().getValue() != null ? dao.products().getValue() : java.util.Collections.<ProductEntity>emptyList()) {
                    if (p.id == localId) { product = p; break; }
                }
            }
            if (product == null && remoteId > 0) {
                product = dao.productByRemoteId(remoteId);
            }

            runOnUiThread(this::bindProductData);
        });

        findViewById(R.id.btn_purchase).setOnClickListener(v -> {
            if (product != null && product.remoteId != null) {
                Intent intent = new Intent(this, PurchaseFormActivity.class);
                intent.putExtra("remote_id", product.remoteId);
                startActivity(intent);
            } else {
                Toast.makeText(this, "El producto debe sincronizarse con el servidor primero.", Toast.LENGTH_SHORT).show();
            }
        });

        View btnPriceHistory = findViewById(R.id.btn_price_history);
        String role = new SessionStore(this).role();
        if ("staff".equals(role)) {
            btnPriceHistory.setVisibility(View.GONE);
        } else {
            btnPriceHistory.setOnClickListener(v -> {
                if (product != null) {
                    Intent intent = new Intent(this, PriceHistoryActivity.class);
                    if (product.remoteId != null && product.remoteId > 0) {
                        intent.putExtra("remote_id", product.remoteId);
                    }
                    intent.putExtra("product_id", product.id);
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "Abre la ficha del producto nuevamente.", Toast.LENGTH_SHORT).show();
                }
            });
        }

        setupMovementForm();
    }

    private void bindProductData() {
        if (product == null) {
            Toast.makeText(this, "Producto no encontrado.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView title = findViewById(R.id.product_title);
        TextView name = findViewById(R.id.name);
        TextView category = findViewById(R.id.category);
        TextView barcode = findViewById(R.id.barcode);
        TextView price = findViewById(R.id.price);
        TextView cost = findViewById(R.id.cost);
        TextView margin = findViewById(R.id.margin);
        TextView supplier = findViewById(R.id.supplier);
        TextView stockInfo = findViewById(R.id.stock_info);
        TextView statusBadge = findViewById(R.id.status_badge);
        ImageView image = findViewById(R.id.product_image);

        title.setText(product.name);
        name.setText(product.name);
        category.setText(product.category != null ? product.category : "Sin categoría");
        barcode.setText("Código: " + (product.barcode != null ? product.barcode : "-"));
        price.setText("Bs. " + String.format(java.util.Locale.getDefault(), "%.2f", product.price));
        cost.setText("Bs. " + String.format(java.util.Locale.getDefault(), "%.2f", product.averageCost));
        margin.setText(String.format(java.util.Locale.getDefault(), "%.1f%%", product.margin));
        supplier.setText(product.supplier != null ? product.supplier : "Sin proveedor");
        stockInfo.setText("Stock Disponible: " + product.stock + " (Mín: " + product.minimumStock + ")");

        if (product.archived) {
            statusBadge.setText("Archivado");
            statusBadge.setBackgroundResource(R.drawable.bg_badge_purple);
            statusBadge.setTextColor(getResources().getColor(R.color.purple, getTheme()));
        } else if (product.stock <= product.minimumStock) {
            statusBadge.setText("Stock Bajo");
            statusBadge.setBackgroundResource(R.drawable.bg_badge_red);
            statusBadge.setTextColor(getResources().getColor(R.color.red, getTheme()));
        } else {
            statusBadge.setText("Activo");
            statusBadge.setBackgroundResource(R.drawable.bg_badge_green);
            statusBadge.setTextColor(getResources().getColor(R.color.green, getTheme()));
        }

        ImageUtils.loadImage(image, product.image);

        if (product.remoteId != null) {
            observeMovements(product.remoteId);
        }
    }

    private void setupMovementForm() {
        RadioButton typeEntrada = findViewById(R.id.type_entrada);
        RadioButton typeSalida = findViewById(R.id.type_salida);
        RadioButton typeAjuste = findViewById(R.id.type_ajuste);
        EditText inputQty = findViewById(R.id.movement_quantity);
        EditText inputReason = findViewById(R.id.movement_reason);
        Button btnSave = findViewById(R.id.btn_save_movement);

        btnSave.setOnClickListener(v -> {
            if (product == null || product.remoteId == null) {
                Toast.makeText(this, "El producto requiere un ID remoto para registrar movimientos.", Toast.LENGTH_LONG).show();
                return;
            }

            String qtyStr = inputQty.getText().toString().trim();
            String reasonStr = inputReason.getText().toString().trim();

            if (qtyStr.isEmpty()) {
                Toast.makeText(this, "Ingresa una cantidad válida", Toast.LENGTH_SHORT).show();
                return;
            }

            int qty = Integer.parseInt(qtyStr);
            if (qty <= 0) {
                Toast.makeText(this, "La cantidad debe ser mayor a cero", Toast.LENGTH_SHORT).show();
                return;
            }

            if (reasonStr.isEmpty()) {
                Toast.makeText(this, "Ingresa un motivo para el movimiento", Toast.LENGTH_SHORT).show();
                return;
            }

            String type = typeEntrada.isChecked() ? "entrada" : (typeSalida.isChecked() ? "salida" : (typeAjuste.isChecked() ? "ajuste" : "perdida"));

            btnSave.setEnabled(false);
            repository.createMovement(product.remoteId, type, qty, reasonStr, new Callback<Object>() {
                @Override
                public void onResponse(Call<Object> call, Response<Object> response) {
                    btnSave.setEnabled(true);
                    if (response.isSuccessful()) {
                        Toast.makeText(ProductDetailActivity.this, "Movimiento confirmado por el servidor", Toast.LENGTH_SHORT).show();
                        inputQty.setText("");
                        inputReason.setText("");

                        Executors.newSingleThreadExecutor().execute(() -> {
                            if ("entrada".equals(type)) product.stock += qty;
                            else if ("salida".equals(type) || "perdida".equals(type)) product.stock = Math.max(0, product.stock - qty);
                            else if ("ajuste".equals(type)) product.stock = qty;

                            dao.upsertProduct(product);
                            runOnUiThread(ProductDetailActivity.this::bindProductData);
                        });
                    } else {
                        Toast.makeText(ProductDetailActivity.this, "Error API " + response.code() + " al guardar movimiento", Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<Object> call, Throwable t) {
                    btnSave.setEnabled(true);
                    Toast.makeText(ProductDetailActivity.this, "Sin conexión. Movimiento no confirmado", Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private boolean showAllMovements = false;

    private void observeMovements(int remoteId) {
        LinearLayout list = findViewById(R.id.movements_list);
        repository.movements(remoteId).observe(this, movements -> {
            if (list == null) return;
            list.removeAllViews();
            if (movements == null || movements.isEmpty()) {
                TextView empty = new TextView(this);
                empty.setText("Sin movimientos registrados.");
                empty.setTextColor(getResources().getColor(R.color.muted, getTheme()));
                empty.setPadding(0, 16, 0, 16);
                list.addView(empty);
                return;
            }

            int totalCount = movements.size();
            List<MovementEntity> toDisplay = movements;
            if (!showAllMovements && totalCount > 10) {
                toDisplay = movements.subList(0, 10);
            }

            if (totalCount > 10) {
                Button btnToggle = new Button(this);
                btnToggle.setText(showAllMovements ? "Mostrar sólo los 10 últimos movimientos" : "Ver todos los movimientos (total: " + totalCount + ")");
                btnToggle.setBackgroundResource(R.drawable.bg_button_secondary);
                btnToggle.setTextColor(getResources().getColor(R.color.purple, getTheme()));
                btnToggle.setTypeface(null, android.graphics.Typeface.BOLD);
                LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(-1, dpToPx(40));
                btnParams.setMargins(0, 0, 0, dpToPx(12));
                btnToggle.setLayoutParams(btnParams);

                btnToggle.setOnClickListener(v -> {
                    showAllMovements = !showAllMovements;
                    observeMovements(remoteId);
                });

                list.addView(btnToggle);
            }

            for (MovementEntity m : toDisplay) {
                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setBackgroundResource(R.drawable.bg_card);
                card.setPadding(32, 24, 32, 24);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
                params.setMargins(0, 0, 0, 16);
                card.setLayoutParams(params);

                TextView title = new TextView(this);
                title.setText(m.type.toUpperCase() + "  •  Cantidad: " + m.quantity);
                title.setTypeface(null, android.graphics.Typeface.BOLD);
                title.setTextColor(getResources().getColor("salida".equalsIgnoreCase(m.type) || "perdida".equalsIgnoreCase(m.type) ? R.color.red : R.color.purple, getTheme()));
                card.addView(title);

                TextView sub = new TextView(this);
                sub.setText("Motivo: " + (m.reason != null ? m.reason : "Sin motivo") + "  •  Stock: " + m.previousStock + " → " + m.newStock);
                sub.setTextColor(getResources().getColor(R.color.muted, getTheme()));
                card.addView(sub);

                list.addView(card);
            }
        });
    }

    private int dpToPx(int dp) {
        return (int) android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }
}
