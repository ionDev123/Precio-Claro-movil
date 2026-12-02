package com.movil.precioclaro.ui;

import com.movil.precioclaro.auth.SessionStore;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

public class LabelsActivity extends SimpleListActivity {
    @Override protected String getTitleText() { return "Etiquetas"; }

    @Override protected void loadContent() {
        if ("staff".equals(new SessionStore(this).role())) {
            addItem("Acceso restringido", "Sólo propietario y supervisor pueden generar etiquetas.");
            return;
        }
        new PriceClaroRepository(getApplication()).products().observe(this, products -> {
            clearItems();
            if (products == null || products.isEmpty()) {
                addItem("Sin productos", "Sincroniza el catálogo antes de generar etiquetas.");
                return;
            }
            for (com.movil.precioclaro.data.entity.ProductEntity p : products) {
                addItem(p.name,
                        "Código " + (p.barcode == null || p.barcode.isEmpty() ? "sin registrar" : p.barcode)
                                + " · Bs. " + String.format(java.util.Locale.getDefault(), "%.2f", p.price));
            }
        });
    }
}
