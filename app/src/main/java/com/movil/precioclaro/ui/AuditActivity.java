package com.movil.precioclaro.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.movil.precioclaro.R;
import com.movil.precioclaro.auth.SessionStore;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuditActivity extends AppCompatActivity {
    private PriceClaroRepository repository;
    private SessionStore session;
    private List<Map<String, Object>> auditEventsList = new ArrayList<>();
    private String searchQuery = "";
    private boolean showAllRecords = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_audit);

        session = new SessionStore(this);
        repository = new PriceClaroRepository(getApplication());

        findViewById(R.id.back).setOnClickListener(v -> finish());

        String role = session.role();
        if ("staff".equals(role)) {
            findViewById(R.id.restricted_notice).setVisibility(View.VISIBLE);
            findViewById(R.id.audit_search_card).setVisibility(View.GONE);
        } else {
            setupSearch();
            loadAuditData();
        }
    }

    private void setupSearch() {
        EditText input = findViewById(R.id.audit_search_input);
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().trim().toLowerCase();
                renderAuditList();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void loadAuditData() {
        repository.loadAudit(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    auditEventsList = response.body();
                    renderAuditList();
                } else {
                    renderError("Error al cargar la bitácora HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                renderError("No se pudo conectar con el servidor para consultar la bitácora.");
            }
        });
    }

    private void renderAuditList() {
        LinearLayout list = findViewById(R.id.audit_list);
        if (list == null) return;
        list.removeAllViews();

        if (auditEventsList.isEmpty()) {
            renderError("Aún no hay eventos registrados en la bitácora.");
            return;
        }

        List<Map<String, Object>> filtered = new ArrayList<>();
        for (Map<String, Object> event : auditEventsList) {
            String user = String.valueOf(event.getOrDefault("usuario", "Sistema")).toLowerCase();
            String action = String.valueOf(event.getOrDefault("accion", "acción")).toLowerCase();
            String entity = String.valueOf(event.getOrDefault("entidad", "entidad")).toLowerCase();
            String detail = String.valueOf(event.getOrDefault("detalle", "")).toLowerCase();

            if (!searchQuery.isEmpty()) {
                if (!user.contains(searchQuery) && !action.contains(searchQuery) && !entity.contains(searchQuery) && !detail.contains(searchQuery)) {
                    continue;
                }
            }
            filtered.add(event);
        }

        if (filtered.isEmpty()) {
            renderError("No se encontraron eventos con la búsqueda introducida.");
            return;
        }

        int totalCount = filtered.size();
        List<Map<String, Object>> toDisplay = filtered;

        // By default show only the 10 most recent records
        if (!showAllRecords && totalCount > 10) {
            toDisplay = filtered.subList(0, 10);
        }

        // Add Toggle View Button at Top if records > 10
        if (totalCount > 10) {
            Button btnToggle = new Button(this);
            btnToggle.setText(showAllRecords ? "Mostrar sólo los 10 últimos registros" : "Ver todos los registros (total: " + totalCount + ")");
            btnToggle.setBackgroundResource(R.drawable.bg_button_secondary);
            btnToggle.setTextColor(getResources().getColor(R.color.purple, getTheme()));
            btnToggle.setTypeface(null, android.graphics.Typeface.BOLD);
            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(-1, dpToPx(44));
            btnParams.setMargins(0, 0, 0, dpToPx(12));
            btnToggle.setLayoutParams(btnParams);

            btnToggle.setOnClickListener(v -> {
                showAllRecords = !showAllRecords;
                renderAuditList();
            });

            list.addView(btnToggle);
        }

        for (Map<String, Object> event : toDisplay) {
            String user = String.valueOf(event.getOrDefault("usuario", "Sistema"));
            String action = String.valueOf(event.getOrDefault("accion", "Acción"));
            String entity = String.valueOf(event.getOrDefault("entidad", "Entidad"));
            String detail = String.valueOf(event.getOrDefault("detalle", ""));

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundResource(R.drawable.bg_card);
            card.setPadding(32, 24, 32, 24);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.setMargins(0, 0, 0, 16);
            card.setLayoutParams(params);

            TextView title = new TextView(this);
            title.setText(action.toUpperCase() + "  •  " + entity);
            title.setTextSize(15);
            title.setTypeface(null, android.graphics.Typeface.BOLD);
            title.setTextColor(getResources().getColor(R.color.purple, getTheme()));
            card.addView(title);

            TextView sub = new TextView(this);
            sub.setText("Usuario: " + user + (detail.isEmpty() ? "" : "  •  " + detail));
            sub.setTextColor(getResources().getColor(R.color.muted, getTheme()));
            card.addView(sub);

            list.addView(card);
        }

        // Add Bottom Toggle Button if expanded
        if (showAllRecords && totalCount > 10) {
            Button btnBottomToggle = new Button(this);
            btnBottomToggle.setText("Mostrar sólo los 10 últimos registros");
            btnBottomToggle.setBackgroundResource(R.drawable.bg_button_secondary);
            btnBottomToggle.setTextColor(getResources().getColor(R.color.purple, getTheme()));
            btnBottomToggle.setTypeface(null, android.graphics.Typeface.BOLD);
            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(-1, dpToPx(44));
            btnParams.setMargins(0, dpToPx(8), 0, dpToPx(16));
            btnBottomToggle.setLayoutParams(btnParams);

            btnBottomToggle.setOnClickListener(v -> {
                showAllRecords = false;
                renderAuditList();
            });

            list.addView(btnBottomToggle);
        }
    }

    private void renderError(String message) {
        LinearLayout list = findViewById(R.id.audit_list);
        if (list == null) return;
        list.removeAllViews();

        TextView empty = new TextView(this);
        empty.setText(message);
        empty.setTextColor(getResources().getColor(R.color.muted, getTheme()));
        empty.setPadding(0, 16, 0, 16);
        list.addView(empty);
    }

    private int dpToPx(int dp) {
        return (int) android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }
}
