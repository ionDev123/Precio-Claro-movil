package com.movil.precioclaro.ui;

import com.movil.precioclaro.data.entity.PriceHistoryEntity;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

public class PriceHistoryActivity extends SimpleListActivity {
    @Override
    protected String getTitleText() { return "Historial de Precios"; }

    @Override
    protected void loadContent() {
        int remoteId = getIntent().getIntExtra("remote_id", 0);
        PriceClaroRepository repository = new PriceClaroRepository(getApplication());

        if (remoteId <= 0) {
            addItem("Sin historial", "El producto no cuenta con ID remoto.", "Vacío", "purple");
            return;
        }

        repository.history(remoteId).observe(this, historyList -> {
            clearItems();
            if (historyList == null || historyList.isEmpty()) {
                addItem("Sin historial registrado", "No existen cambios de precio registrados para este producto.", "Vacío", "purple");
                return;
            }

            for (PriceHistoryEntity h : historyList) {
                String title = "Bs. " + String.format(java.util.Locale.getDefault(), "%.2f", h.price)
                        + "  •  Margen: " + String.format(java.util.Locale.getDefault(), "%.1f%%", h.margin);
                String sub = "Fecha: " + (h.date != null ? h.date : "Sin fecha")
                        + "  •  Proveedor: " + (h.supplier != null ? h.supplier : "Sin proveedor");

                addItem(title, sub, "Historial", "purple");
            }
        });
    }
}
