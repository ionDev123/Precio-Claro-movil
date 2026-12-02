package com.movil.precioclaro.ui;

import android.content.Intent;
import android.widget.Button;

import com.movil.precioclaro.data.repository.PriceClaroRepository;

public class PurchasesActivity extends SimpleListActivity {
    @Override protected String getTitleText() { return "Compras"; }

    @Override protected void loadContent() {
        Button create = new Button(this);
        create.setText("Registrar compra");
        create.setOnClickListener(v -> startActivity(new Intent(this, PurchaseFormActivity.class)));
        addView(create);

        new PriceClaroRepository(getApplication()).synchronize(new PriceClaroRepository.SyncCallback() {
            @Override public void onSuccess(int products, int suppliers, int categories) {
                addItem("Compras", "Datos sincronizados. Usa el producto por ID remoto para registrar una compra.");
            }
            @Override public void onHttpError(int status) { addItem("Sincronización", "Error API " + status); }
            @Override public void onFailure(String message) { addItem("Sincronización", "Datos locales conservados"); }
        });
    }
}
