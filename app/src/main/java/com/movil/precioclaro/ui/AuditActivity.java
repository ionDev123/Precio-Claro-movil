package com.movil.precioclaro.ui;

import android.widget.Toast;

import com.movil.precioclaro.auth.SessionStore;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuditActivity extends SimpleListActivity {
    @Override protected String getTitleText() { return "Bitácora"; }

    @Override protected void loadContent() {
        String role = new SessionStore(this).role();
        if (!"owner".equals(role) && !"manager".equals(role)) {
            addItem("Acceso restringido", "Sólo propietario y supervisor pueden consultar auditoría.");
            return;
        }
        new PriceClaroRepository(getApplication()).loadAudit(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    addItem("Sin auditoría", "Error HTTP " + response.code());
                    return;
                }
                if (response.body().isEmpty()) {
                    addItem("Sin eventos", "No hay acciones registradas.");
                    return;
                }
                for (Map<String, Object> event : response.body()) {
                    String user = String.valueOf(event.getOrDefault("usuario", "Sistema"));
                    String action = String.valueOf(event.getOrDefault("accion", "acción"));
                    String entity = String.valueOf(event.getOrDefault("entidad", "entidad"));
                    String detail = String.valueOf(event.getOrDefault("detalle", ""));
                    addItem(action + " · " + entity, user + " · " + detail);
                }
            }

            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable error) {
                Toast.makeText(AuditActivity.this, "No se pudo cargar la bitácora", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
