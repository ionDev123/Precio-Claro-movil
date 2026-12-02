package com.movil.precioclaro.ui;

import com.movil.precioclaro.auth.SessionStore;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UsersActivity extends SimpleListActivity {
    @Override protected String getTitleText() { return "Usuarios"; }

    @Override protected void loadContent() {
        if (!"owner".equals(new SessionStore(this).role())) {
            addItem("Acceso restringido", "Sólo el propietario puede administrar usuarios.");
            return;
        }

        new PriceClaroRepository(getApplication()).loadUsers(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    addItem("Usuarios", "Error HTTP " + response.code());
                    return;
                }
                if (response.body().isEmpty()) {
                    addItem("Sin usuarios", "No hay cuentas registradas.");
                    return;
                }
                for (Map<String, Object> user : response.body()) {
                    String email = String.valueOf(user.getOrDefault("email", "Sin correo"));
                    String role = String.valueOf(user.getOrDefault("role", "staff"));
                    Object active = user.get("isActive");
                    Object pending = user.get("pendingActivation");
                    String state = Boolean.TRUE.equals(pending) ? "Invitación pendiente"
                            : Boolean.TRUE.equals(active) ? "Activo" : "Inactivo";
                    addItem(email, role + " · " + state);
                }
            }

            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable error) {
                addItem("Usuarios", "No se pudo conectar con la API.");
            }
        });
    }
}
