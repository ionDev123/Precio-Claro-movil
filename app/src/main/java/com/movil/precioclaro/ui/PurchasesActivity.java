package com.movil.precioclaro.ui;

import android.content.Intent;
import android.view.View;
import android.widget.Button;

import com.movil.precioclaro.data.dao.AppDao;
import com.movil.precioclaro.data.db.AppDatabase;
import com.movil.precioclaro.data.entity.PurchaseEntity;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

import java.util.List;

public class PurchasesActivity extends SimpleListActivity {
    private boolean showAllPurchases = false;
    private AppDao dao;

    @Override
    protected String getTitleText() { return "Historial de Compras"; }

    @Override
    protected void loadContent() {
        dao = AppDatabase.get(getApplication()).dao();
        PriceClaroRepository repository = new PriceClaroRepository(getApplication());

        Button create = new Button(this);
        create.setText("Seleccionar producto para comprar");
        create.setOnClickListener(v -> startActivity(new Intent(this, MainActivity.class)));
        addView(create);

        observePurchases();
    }

    private void observePurchases() {
        dao.allPurchases().observe(this, this::renderPurchasesList);
    }

    private void renderPurchasesList(List<PurchaseEntity> purchases) {
        clearItems();

        Button create = new Button(this);
        create.setText("Seleccionar producto para comprar");
        create.setOnClickListener(v -> startActivity(new Intent(this, MainActivity.class)));
        addView(create);

        if (purchases == null || purchases.isEmpty()) {
            addItem("Sin compras registradas", "Selecciona un producto para ingresar un nuevo lote de mercancía.", "Vacío", "purple");
            return;
        }

        int totalCount = purchases.size();
        List<PurchaseEntity> toDisplay = purchases;
        if (!showAllPurchases && totalCount > 10) {
            toDisplay = purchases.subList(0, 10);
        }

        if (totalCount > 10) {
            Button btnToggle = new Button(this);
            btnToggle.setText(showAllPurchases ? "Mostrar sólo las 10 últimas compras" : "Ver todas las compras (total: " + totalCount + ")");
            btnToggle.setOnClickListener(v -> {
                showAllPurchases = !showAllPurchases;
                renderPurchasesList(purchases);
            });
            addView(btnToggle);
        }

        for (PurchaseEntity p : toDisplay) {
            String title = "Lote: " + (p.lot != null ? p.lot : "LOTE-MOVIL") + "  •  Cantidad: " + p.quantity;
            String sub = "Costo Unit: Bs. " + String.format(java.util.Locale.getDefault(), "%.2f", p.unitCost)
                    + "  •  Total: Bs. " + String.format(java.util.Locale.getDefault(), "%.2f", p.totalCost)
                    + "\nFecha: " + (p.purchaseDate != null ? p.purchaseDate : "-")
                    + (p.supplier != null ? "  •  Proveedor: " + p.supplier : "");

            addItem(title, sub, "Compra", "green");
        }
    }
}
