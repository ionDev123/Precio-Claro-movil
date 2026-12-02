package com.movil.precioclaro.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.movil.precioclaro.R;
import com.movil.precioclaro.api.ApiClient;
import com.movil.precioclaro.auth.SessionStore;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UsersActivity extends AppCompatActivity {
    private PriceClaroRepository repository;
    private SessionStore session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_users);

        session = new SessionStore(this);
        repository = new PriceClaroRepository(getApplication());

        findViewById(R.id.back).setOnClickListener(v -> finish());

        String role = session.role();
        if (!"owner".equals(role)) {
            findViewById(R.id.restricted_notice).setVisibility(View.VISIBLE);
            findViewById(R.id.invite_card).setVisibility(View.GONE);
        } else {
            setupInviteForm();
        }

        loadUsersList();
    }

    private void setupInviteForm() {
        EditText emailInput = findViewById(R.id.invite_email_input);
        Spinner roleSpinner = findViewById(R.id.role_spinner);
        Button btnInvite = findViewById(R.id.btn_send_invite);

        String[] roles = new String[]{"staff (Personal)", "manager (Supervisor)", "owner (Propietario)"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(adapter);

        btnInvite.setOnClickListener(v -> {
            String email = emailInput.getText().toString().trim().toLowerCase();
            if (!email.contains("@")) {
                Toast.makeText(this, "Ingresa un correo electrónico válido", Toast.LENGTH_SHORT).show();
                return;
            }

            int pos = roleSpinner.getSelectedItemPosition();
            String roleVal = pos == 0 ? "staff" : (pos == 1 ? "manager" : "owner");

            btnInvite.setEnabled(false);
            repository.inviteUser(email, roleVal, new Callback<Map<String, Object>>() {
                @Override
                public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                    btnInvite.setEnabled(true);
                    if (response.isSuccessful()) {
                        Toast.makeText(UsersActivity.this, "Invitación enviada a " + email, Toast.LENGTH_SHORT).show();
                        emailInput.setText("");
                        loadUsersList();
                    } else {
                        Toast.makeText(UsersActivity.this, "Error API " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                    btnInvite.setEnabled(true);
                    Toast.makeText(UsersActivity.this, "Error de red al enviar invitación", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void loadUsersList() {
        LinearLayout list = findViewById(R.id.users_list);
        if (list == null) return;

        repository.loadUsers(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                list.removeAllViews();
                if (!response.isSuccessful() || response.body() == null || response.body().isEmpty()) {
                    TextView empty = new TextView(UsersActivity.this);
                    empty.setText("No hay usuarios registrados o falló la respuesta.");
                    empty.setTextColor(getResources().getColor(R.color.muted, getTheme()));
                    empty.setPadding(0, 16, 0, 16);
                    list.addView(empty);
                    return;
                }

                for (Map<String, Object> u : response.body()) {
                    Number userIdNum = (Number) u.get("id");
                    final int userId = userIdNum != null ? userIdNum.intValue() : 0;
                    String email = String.valueOf(u.getOrDefault("email", "Sin correo"));
                    String role = String.valueOf(u.getOrDefault("role", "staff"));
                    Object activeObj = u.get("isActive");
                    Object pendingObj = u.get("pendingActivation");

                    final boolean isActive = Boolean.TRUE.equals(activeObj);
                    final boolean isPending = Boolean.TRUE.equals(pendingObj);

                    String state = isPending ? "Pendiente" : (isActive ? "Activo" : "Inactivo");
                    int badgeColor = isActive ? R.color.green : (isPending ? R.color.purple : R.color.red);

                    LinearLayout card = new LinearLayout(UsersActivity.this);
                    card.setOrientation(LinearLayout.VERTICAL);
                    card.setBackgroundResource(R.drawable.bg_card);
                    card.setPadding(32, 24, 32, 24);
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
                    params.setMargins(0, 0, 0, 16);
                    card.setLayoutParams(params);

                    TextView title = new TextView(UsersActivity.this);
                    title.setText(email + "  •  " + state);
                    title.setTextSize(15);
                    title.setTypeface(null, android.graphics.Typeface.BOLD);
                    title.setTextColor(getResources().getColor(badgeColor, getTheme()));
                    card.addView(title);

                    TextView sub = new TextView(UsersActivity.this);
                    sub.setText("Rol asignado: " + role.toUpperCase());
                    sub.setTextColor(getResources().getColor(R.color.muted, getTheme()));
                    card.addView(sub);

                    // User Management Action Row (Owner only)
                    if ("owner".equals(session.role()) && userId > 0) {
                        LinearLayout actionsRow = new LinearLayout(UsersActivity.this);
                        actionsRow.setOrientation(LinearLayout.HORIZONTAL);
                        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(-1, -2);
                        actionParams.setMargins(0, 16, 0, 0);
                        actionsRow.setLayoutParams(actionParams);

                        if (isPending) {
                            Button btnResend = new Button(UsersActivity.this);
                            btnResend.setText("Reenviar");
                            btnResend.setTextSize(12);
                            btnResend.setBackgroundResource(R.drawable.bg_button_secondary);
                            btnResend.setTextColor(getResources().getColor(R.color.purple, getTheme()));
                            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(0, dpToPx(36), 1f);
                            btnParams.setMarginEnd(dpToPx(6));
                            btnResend.setLayoutParams(btnParams);

                            btnResend.setOnClickListener(v -> {
                                ApiClient.get(UsersActivity.this).service().resendInvite(userId).enqueue(new Callback<Object>() {
                                    @Override
                                    public void onResponse(Call<Object> call, Response<Object> response) {
                                        Toast.makeText(UsersActivity.this, "Invitación reenviada a " + email, Toast.LENGTH_SHORT).show();
                                    }
                                    @Override public void onFailure(Call<Object> call, Throwable t) {
                                        Toast.makeText(UsersActivity.this, "Error de red", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            });

                            Button btnCancelInv = new Button(UsersActivity.this);
                            btnCancelInv.setText("Cancelar");
                            btnCancelInv.setTextSize(12);
                            btnCancelInv.setBackgroundResource(R.drawable.bg_badge_red);
                            btnCancelInv.setTextColor(getResources().getColor(R.color.red, getTheme()));
                            LinearLayout.LayoutParams btnCancelParams = new LinearLayout.LayoutParams(0, dpToPx(36), 1f);
                            btnCancelParams.setMarginStart(dpToPx(6));
                            btnCancelInv.setLayoutParams(btnCancelParams);

                            btnCancelInv.setOnClickListener(v -> {
                                ApiClient.get(UsersActivity.this).service().cancelInvite(userId).enqueue(new Callback<Object>() {
                                    @Override
                                    public void onResponse(Call<Object> call, Response<Object> response) {
                                        Toast.makeText(UsersActivity.this, "Invitación cancelada", Toast.LENGTH_SHORT).show();
                                        loadUsersList();
                                    }
                                    @Override public void onFailure(Call<Object> call, Throwable t) {
                                        Toast.makeText(UsersActivity.this, "Error de red", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            });

                            actionsRow.addView(btnResend);
                            actionsRow.addView(btnCancelInv);
                        } else {
                            Button btnResetPass = new Button(UsersActivity.this);
                            btnResetPass.setText("Restablecer Clave");
                            btnResetPass.setTextSize(11);
                            btnResetPass.setBackgroundResource(R.drawable.bg_button_secondary);
                            btnResetPass.setTextColor(getResources().getColor(R.color.purple, getTheme()));
                            LinearLayout.LayoutParams btnResetParams = new LinearLayout.LayoutParams(0, dpToPx(36), 1f);
                            btnResetParams.setMarginEnd(dpToPx(6));
                            btnResetPass.setLayoutParams(btnResetParams);

                            btnResetPass.setOnClickListener(v -> {
                                ApiClient.get(UsersActivity.this).service().resetPassword(userId).enqueue(new Callback<Object>() {
                                    @Override
                                    public void onResponse(Call<Object> call, Response<Object> response) {
                                        Toast.makeText(UsersActivity.this, "Enlace de restablecimiento enviado a " + email, Toast.LENGTH_SHORT).show();
                                    }
                                    @Override public void onFailure(Call<Object> call, Throwable t) {
                                        Toast.makeText(UsersActivity.this, "Error de red", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            });

                            Button btnStatus = new Button(UsersActivity.this);
                            btnStatus.setText(isActive ? "Desactivar" : "Activar");
                            btnStatus.setTextSize(11);
                            btnStatus.setBackgroundResource(isActive ? R.drawable.bg_badge_red : R.drawable.bg_badge_green);
                            btnStatus.setTextColor(getResources().getColor(isActive ? R.color.red : R.color.green, getTheme()));
                            LinearLayout.LayoutParams btnStatusParams = new LinearLayout.LayoutParams(0, dpToPx(36), 1f);
                            btnStatusParams.setMarginStart(dpToPx(6));
                            btnStatus.setLayoutParams(btnStatusParams);

                            btnStatus.setOnClickListener(v -> {
                                Map<String, Object> req = new HashMap<>();
                                req.put("isActive", !isActive);
                                ApiClient.get(UsersActivity.this).service().setUserStatus(userId, req).enqueue(new Callback<Object>() {
                                    @Override
                                    public void onResponse(Call<Object> call, Response<Object> response) {
                                        Toast.makeText(UsersActivity.this, "Estado actualizado", Toast.LENGTH_SHORT).show();
                                        loadUsersList();
                                    }
                                    @Override public void onFailure(Call<Object> call, Throwable t) {
                                        Toast.makeText(UsersActivity.this, "Error de red", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            });

                            actionsRow.addView(btnResetPass);
                            actionsRow.addView(btnStatus);
                        }

                        card.addView(actionsRow);
                    }

                    list.addView(card);
                }
            }

            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                list.removeAllViews();
                TextView empty = new TextView(UsersActivity.this);
                empty.setText("Error de conexión al cargar usuarios.");
                empty.setTextColor(getResources().getColor(R.color.muted, getTheme()));
                empty.setPadding(0, 16, 0, 16);
                list.addView(empty);
            }
        });
    }

    private int dpToPx(int dp) {
        return (int) android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }
}
