package com.movil.precioclaro.ui;

import android.content.Intent;
import android.widget.Button;
import android.widget.Toast;

import com.movil.precioclaro.auth.SessionStore;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

public class ProductsActivity extends SimpleListActivity {
    @Override protected String getTitleText() { return "Productos e inventario"; }

    @Override protected void loadContent() {
        PriceClaroRepository repository = new PriceClaroRepository(getApplication());
        SessionStore session = new SessionStore(this);
        String role = session.role();

        Button syncBtn = new Button(this);
        syncBtn.setText("Sincronizar productos");
        syncBtn.setOnClickListener(v -> {
            syncBtn.setEnabled(false);
            repository.synchronize(new PriceClaroRepository.SyncCallback() {
                @Override
                public void onSuccess(int p, int s, int c) {
                    syncBtn.setEnabled(true);
                    Toast.makeText(ProductsActivity.this, "Sincronizados " + p + " productos", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onHttpError(int status) {
                    syncBtn.setEnabled(true);
                    if (status == 401) {
                        session.clear();
                        Toast.makeText(ProductsActivity.this, "Sesión expirada. Por favor vuelve a iniciar sesión.", Toast.LENGTH_LONG).show();
                        startActivity(new Intent(ProductsActivity.this, LoginActivity.class));
                        finish();
                        return;
                    }
                    Toast.makeText(ProductsActivity.this, "Error API " + status, Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFailure(String msg) {
                    syncBtn.setEnabled(true);
                    Toast.makeText(ProductsActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            });
        });

        repository.allProducts().observe(this, products -> {
            clearItems();
            addView(syncBtn);
            if (!"staff".equals(role)) {
                Button create = new Button(this);
                create.setText("Nuevo producto");
                create.setOnClickListener(v -> startActivity(new Intent(this, ProductEditorActivity.class)));
                addView(create);
            }

            if (products == null || products.isEmpty()) {
                addItem("Sin productos", "Presiona 'Sincronizar productos' para descargar los datos.", "Vacío", "purple");
                return;
            }
            for (com.movil.precioclaro.data.entity.ProductEntity p : products) {
                String statusText = p.archived ? "Archivado" : (p.stock <= p.minimumStock ? "Stock Bajo" : "Activo");
                String badgeType = p.archived ? "purple" : (p.stock <= p.minimumStock ? "red" : "green");

                String sub = "Bs. " + String.format(java.util.Locale.getDefault(), "%.2f", p.price)
                        + "  •  Stock: " + p.stock + " (Mín: " + p.minimumStock + ")"
                        + (p.category != null ? "  •  " + p.category : "")
                        + "  •  ID: " + (p.remoteId == null ? "Local" : p.remoteId);

                android.view.View itemCard = addItem((p.name != null && !p.name.trim().isEmpty()) ? p.name : "Producto #" + (p.remoteId != null ? p.remoteId : p.id),
                        sub, statusText, badgeType, p.image);

                itemCard.setOnClickListener(v -> {
                    Intent intent = new Intent(ProductsActivity.this, ProductDetailActivity.class);
                    intent.putExtra("product_id", p.id);
                    if (p.remoteId != null) intent.putExtra("remote_id", p.remoteId);
                    startActivity(intent);
                });
            }
        });
    }
}
