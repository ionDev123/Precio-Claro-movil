package com.movil.precioclaro.ui;

import com.movil.precioclaro.data.repository.PriceClaroRepository;

public class CatalogActivity extends SimpleListActivity {
    @Override protected String getTitleText() { return "Catálogo"; }

    @Override protected void loadContent() {
        PriceClaroRepository repository = new PriceClaroRepository(getApplication());
        repository.categories().observe(this, categories -> {
            if (categories == null || categories.isEmpty()) addItem("Categorías", "Sin categorías sincronizadas.");
            else for (com.movil.precioclaro.data.entity.CategoryEntity c : categories) addItem(c.name, c.description);
        });
        repository.suppliers().observe(this, suppliers -> {
            if (suppliers == null || suppliers.isEmpty()) addItem("Proveedores", "Sin proveedores sincronizados.");
            else for (com.movil.precioclaro.data.entity.SupplierEntity s : suppliers) addItem(s.name, s.email + " · " + s.phone);
        });
    }
}
