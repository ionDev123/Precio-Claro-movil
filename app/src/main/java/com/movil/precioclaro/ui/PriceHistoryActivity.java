package com.movil.precioclaro.ui;

import com.movil.precioclaro.data.dao.AppDao;
import com.movil.precioclaro.data.db.AppDatabase;
import com.movil.precioclaro.data.entity.PriceHistoryEntity;
import com.movil.precioclaro.data.entity.ProductEntity;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.Executors;

public class PriceHistoryActivity extends SimpleListActivity {
    private AppDao dao;

    @Override
    protected String getTitleText() { return "Historial de Precios"; }

    @Override
    protected void loadContent() {
        dao = AppDatabase.get(getApplication()).dao();
        PriceClaroRepository repository = new PriceClaroRepository(getApplication());

        int remoteId = getIntent().getIntExtra("remote_id", 0);
        int productId = getIntent().getIntExtra("product_id", 0);

        repository.history(remoteId).observe(this, historyList -> {
            clearItems();
            Set<String> seenKeys = new HashSet<>();

            if (historyList != null && !historyList.isEmpty()) {
                for (PriceHistoryEntity h : historyList) {
                    if (h == null) continue;
                    String dateStr = h.date != null ? h.date.trim() : "";
                    String formattedPrice = String.format(Locale.US, "%.2f", h.price);
                    String key = dateStr + "_" + formattedPrice;

                    if (seenKeys.contains(key)) continue;
                    seenKeys.add(key);

                    String title = "Bs. " + String.format(Locale.getDefault(), "%.2f", h.price)
                            + "  •  Margen: " + String.format(Locale.getDefault(), "%.1f%%", h.margin);
                    String sub = "Fecha: " + (!dateStr.isEmpty() ? dateStr : "Registro de Cambio")
                            + "  •  Proveedor: " + (h.supplier != null ? h.supplier : "General");

                    addItem(title, sub, "Historial", "purple");
                }
            }

            // Always display current product price as fallback entry if not already present
            Executors.newSingleThreadExecutor().execute(() -> {
                ProductEntity product = null;
                if (remoteId > 0) {
                    product = dao.productByRemoteId(remoteId);
                }
                if (product == null && productId > 0) {
                    for (ProductEntity p : dao.products().getValue() != null ? dao.products().getValue() : java.util.Collections.<ProductEntity>emptyList()) {
                        if (p.id == productId) { product = p; break; }
                    }
                }

                if (product != null) {
                    final ProductEntity p = product;
                    runOnUiThread(() -> {
                        String currentFormattedPrice = String.format(Locale.US, "%.2f", p.price);
                        String currentKey = "_" + currentFormattedPrice;
                        if (!seenKeys.contains(currentKey)) {
                            String title = "Bs. " + String.format(Locale.getDefault(), "%.2f", p.price)
                                    + "  •  Margen: " + String.format(Locale.getDefault(), "%.1f%%", p.margin);
                            String sub = "Precio Actual Registrado  •  Proveedor: " + (p.supplier != null ? p.supplier : "General");
                            addItem(title, sub, "Precio Actual", "green");
                        }
                    });
                }
            });
        });
    }
}
