package com.movil.precioclaro.ui;

import com.movil.precioclaro.auth.SessionStore;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

public class OffersActivity extends SimpleListActivity {
    @Override protected String getTitleText() { return "Ofertas"; }

    @Override protected void loadContent() {
        if ("staff".equals(new SessionStore(this).role())) {
            addItem("Acceso restringido", "Sólo propietario y supervisor pueden generar ofertas.");
            return;
        }
        new PriceClaroRepository(getApplication()).products().observe(this, products -> {
            clearItems();
            if (products == null || products.isEmpty()) {
                addItem("Sin productos", "Sincroniza el catálogo antes de generar ofertas.");
                return;
            }
            for (com.movil.precioclaro.data.entity.ProductEntity p : products) {
                addItem(p.name,
                        "Precio Bs. " + String.format(java.util.Locale.getDefault(), "%.2f", p.price)
                                + (p.promotionalPrice > 0 ? " · Promoción Bs. " + String.format(java.util.Locale.getDefault(), "%.2f", p.promotionalPrice) : " · Sin promoción"));
            }
        });
    }
}
