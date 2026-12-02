package com.movil.precioclaro.ui;

import android.content.Intent;
import android.widget.Button;

import com.movil.precioclaro.auth.SessionStore;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

public class ProductsActivity extends SimpleListActivity {
    @Override protected String getTitleText() { return "Productos e inventario"; }

    @Override protected void loadContent() {
        String role = new SessionStore(this).role();
        if (!"staff".equals(role)) {
            Button create = new Button(this);
            create.setText("Nuevo producto");
            create.setOnClickListener(v -> startActivity(new Intent(this, ProductEditorActivity.class)));
            addView(create);
        }

        new PriceClaroRepository(getApplication()).products().observe(this, products -> {
            if (products == null || products.isEmpty()) {
                addItem("Sin productos", "Sincroniza desde la pantalla principal.");
                return;
            }
            for (com.movil.precioclaro.data.entity.ProductEntity p : products) {
                addItem(p.name, "Bs. " + String.format(java.util.Locale.getDefault(), "%.2f", p.price)
                        + " · Stock " + p.stock + " · Mínimo " + p.minimumStock
                        + " · " + (p.archived ? "Archivado" : "Activo")
                        + " · ID remoto " + (p.remoteId == null ? "pendiente" : p.remoteId));
            }
        });
    }
}
