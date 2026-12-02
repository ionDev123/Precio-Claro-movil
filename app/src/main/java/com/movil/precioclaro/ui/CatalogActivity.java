package com.movil.precioclaro.ui;

import android.content.Intent;
import android.widget.Button;

import com.movil.precioclaro.data.entity.CategoryEntity;
import com.movil.precioclaro.data.entity.SupplierEntity;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CatalogActivity extends SimpleListActivity {
    private List<CategoryEntity> latestCategories = null;
    private List<SupplierEntity> latestSuppliers = null;

    @Override protected String getTitleText() { return "Catálogo"; }

    @Override protected void loadContent() {
        PriceClaroRepository repository = new PriceClaroRepository(getApplication());

        repository.categories().observe(this, categories -> {
            latestCategories = categories;
            renderCatalogUI();
        });

        repository.suppliers().observe(this, suppliers -> {
            latestSuppliers = suppliers;
            renderCatalogUI();
        });
    }

    private void renderCatalogUI() {
        clearItems();

        Button btnCat = new Button(this);
        btnCat.setText("Administrar Categorías");
        btnCat.setOnClickListener(v -> startActivity(new Intent(this, CategoriesActivity.class)));
        addView(btnCat);

        Button btnSupp = new Button(this);
        btnSupp.setText("Administrar Proveedores");
        btnSupp.setOnClickListener(v -> startActivity(new Intent(this, SuppliersActivity.class)));
        addView(btnSupp);

        Set<String> seenCategories = new HashSet<>();
        if (latestCategories != null && !latestCategories.isEmpty()) {
            for (CategoryEntity c : latestCategories) {
                if (c == null || c.name == null || c.name.trim().isEmpty()) continue;
                String cleanName = c.name.trim().toLowerCase();
                if (seenCategories.contains(cleanName)) continue;
                seenCategories.add(cleanName);

                addItem(c.name.trim(), c.description != null ? c.description : "Sin descripción", "Categoría", "purple");
            }
        }

        Set<String> seenSuppliers = new HashSet<>();
        if (latestSuppliers != null && !latestSuppliers.isEmpty()) {
            for (SupplierEntity s : latestSuppliers) {
                if (s == null || s.name == null || s.name.trim().isEmpty()) continue;
                String cleanName = s.name.trim().toLowerCase();
                if (seenSuppliers.contains(cleanName)) continue;
                seenSuppliers.add(cleanName);

                addItem(s.name.trim(), (s.email != null ? s.email : "") + "  •  " + (s.phone != null ? s.phone : ""), "Proveedor", "green");
            }
        }
    }
}
