package com.movil.precioclaro.ui;

import com.movil.precioclaro.data.repository.PriceClaroRepository;

public class ReportsActivity extends SimpleListActivity {
    @Override protected String getTitleText() { return "Reportes"; }

    @Override protected void loadContent() {
        new PriceClaroRepository(getApplication()).products().observe(this, products -> {
            clearItems();
            if (products == null) return;
            int stockBajo = 0;
            double valor = 0;
            for (com.movil.precioclaro.data.entity.ProductEntity p : products) {
                valor += p.stock * p.price;
                if (p.stock <= p.minimumStock) stockBajo++;
            }
            addItem("Valor de inventario", "Bs. " + String.format(java.util.Locale.getDefault(), "%.2f", valor));
            addItem("Stock bajo", String.valueOf(stockBajo));
            addItem("Productos activos", String.valueOf(products.size()));
        });
    }
}
