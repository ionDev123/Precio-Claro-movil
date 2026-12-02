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
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.movil.precioclaro.R;
import com.movil.precioclaro.auth.SessionStore;
import com.movil.precioclaro.data.dao.AppDao;
import com.movil.precioclaro.data.db.AppDatabase;
import com.movil.precioclaro.data.entity.CategoryEntity;
import com.movil.precioclaro.data.entity.ProductEntity;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoriesActivity extends AppCompatActivity {
    private PriceClaroRepository repository;
    private AppDao dao;
    private SessionStore session;

    private List<CategoryEntity> categoryList = new ArrayList<>();
    private List<ProductEntity> productList = new ArrayList<>();
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categories);

        session = new SessionStore(this);
        repository = new PriceClaroRepository(getApplication());
        dao = AppDatabase.get(getApplication()).dao();

        findViewById(R.id.back).setOnClickListener(v -> finish());

        String role = session.role();
        Button btnAdd = findViewById(R.id.btn_save_category);
        if (btnAdd != null) {
            btnAdd.setText("Añadir Categoría");
            if ("staff".equals(role)) {
                btnAdd.setVisibility(View.GONE);
                findViewById(R.id.restricted_notice).setVisibility(View.VISIBLE);
            } else {
                btnAdd.setOnClickListener(v -> startActivity(new Intent(this, CategoryEditorActivity.class)));
            }
        }

        setupSearch();
        observeData();
    }

    private void setupSearch() {
        EditText input = findViewById(R.id.search_input);
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().trim().toLowerCase();
                renderCategoryList();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void observeData() {
        repository.categories().observe(this, categories -> {
            if (categories != null) categoryList = categories;
            renderCategoryList();
        });

        repository.allProducts().observe(this, products -> {
            if (products != null) productList = products;
            renderCategoryList();
        });
    }

    private void renderCategoryList() {
        LinearLayout list = findViewById(R.id.categories_list);
        if (list == null) return;
        list.removeAllViews();

        if (categoryList.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No hay categorías registradas en la base de datos.");
            empty.setTextColor(getResources().getColor(R.color.muted, getTheme()));
            empty.setPadding(16, 24, 16, 24);
            list.addView(empty);
            return;
        }

        Set<String> seenNames = new HashSet<>();
        String role = session.role();

        for (CategoryEntity c : categoryList) {
            if (c == null || c.name == null || c.name.trim().isEmpty()) continue;
            String cleanName = c.name.trim().toLowerCase();

            if (seenNames.contains(cleanName)) continue;
            seenNames.add(cleanName);

            if (!searchQuery.isEmpty()) {
                String desc = c.description != null ? c.description.toLowerCase() : "";
                if (!cleanName.contains(searchQuery) && !desc.contains(searchQuery)) {
                    continue;
                }
            }

            int count = 0;
            for (ProductEntity p : productList) {
                if (p != null && p.category != null && p.category.trim().equalsIgnoreCase(c.name.trim())) {
                    count++;
                }
            }

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundResource(R.drawable.bg_card);
            card.setPadding(32, 24, 32, 24);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.setMargins(0, 0, 0, 16);
            card.setLayoutParams(params);

            // Top Row (Name + Count Badge)
            LinearLayout topRow = new LinearLayout(this);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(android.view.Gravity.CENTER_VERTICAL);

            TextView title = new TextView(this);
            title.setText(c.name.trim());
            title.setTextSize(16);
            title.setTypeface(null, android.graphics.Typeface.BOLD);
            title.setTextColor(getResources().getColor(R.color.text, getTheme()));
            topRow.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));

            TextView badge = new TextView(this);
            badge.setText(count + " productos");
            badge.setTextSize(11);
            badge.setTypeface(null, android.graphics.Typeface.BOLD);
            badge.setBackgroundResource(R.drawable.bg_badge_purple);
            badge.setTextColor(getResources().getColor(R.color.purple, getTheme()));
            badge.setPadding(16, 6, 16, 6);
            topRow.addView(badge);

            card.addView(topRow);

            if (c.description != null && !c.description.trim().isEmpty()) {
                TextView sub = new TextView(this);
                sub.setText(c.description.trim());
                sub.setTextSize(13);
                sub.setTextColor(getResources().getColor(R.color.muted, getTheme()));
                LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
                subParams.setMargins(0, 8, 0, 0);
                card.addView(sub, subParams);
            }

            // Actions row (Edit / Delete)
            if ("owner".equals(role) || "manager".equals(role)) {
                LinearLayout actionsRow = new LinearLayout(this);
                actionsRow.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(-1, -2);
                actionParams.setMargins(0, 16, 0, 0);
                actionsRow.setLayoutParams(actionParams);

                Button btnEdit = new Button(this);
                btnEdit.setText("Editar");
                btnEdit.setTextSize(12);
                btnEdit.setBackgroundResource(R.drawable.bg_button_secondary);
                btnEdit.setTextColor(getResources().getColor(R.color.purple, getTheme()));
                LinearLayout.LayoutParams btnEditParams = new LinearLayout.LayoutParams(0, dpToPx(38), 1f);
                btnEditParams.setMarginEnd(dpToPx(6));
                btnEdit.setLayoutParams(btnEditParams);

                btnEdit.setOnClickListener(v -> {
                    Intent intent = new Intent(CategoriesActivity.this, CategoryEditorActivity.class);
                    intent.putExtra("category_id", c.id);
                    if (c.remoteId != null) intent.putExtra("remote_id", c.remoteId);
                    startActivity(intent);
                });

                actionsRow.addView(btnEdit);

                if ("owner".equals(role)) {
                    Button btnDelete = new Button(this);
                    btnDelete.setText("Eliminar");
                    btnDelete.setTextSize(12);
                    btnDelete.setBackgroundResource(R.drawable.bg_badge_red);
                    btnDelete.setTextColor(getResources().getColor(R.color.red, getTheme()));
                    LinearLayout.LayoutParams btnDelParams = new LinearLayout.LayoutParams(0, dpToPx(38), 1f);
                    btnDelParams.setMarginStart(dpToPx(6));
                    btnDelete.setLayoutParams(btnDelParams);

                    final int productCount = count;
                    btnDelete.setOnClickListener(v -> {
                        if (productCount > 0) {
                            Toast.makeText(this, "No se puede eliminar la categoría porque tiene " + productCount + " producto(s) asignados.", Toast.LENGTH_LONG).show();
                            return;
                        }
                        if (c.remoteId == null || c.remoteId <= 0) {
                            Executors.newSingleThreadExecutor().execute(() -> dao.categories());
                            return;
                        }

                        new AlertDialog.Builder(this)
                                .setTitle("Eliminar Categoría")
                                .setMessage("¿Estás seguro de eliminar '" + c.name + "'?")
                                .setPositiveButton("Eliminar", (dialog, which) -> {
                                    com.movil.precioclaro.api.ApiClient.get(this).service().deleteCategory(c.remoteId).enqueue(new Callback<Object>() {
                                        @Override
                                        public void onResponse(Call<Object> call, Response<Object> response) {
                                            if (response.isSuccessful()) {
                                                Toast.makeText(CategoriesActivity.this, "Categoría eliminada", Toast.LENGTH_SHORT).show();
                                                Executors.newSingleThreadExecutor().execute(() -> dao.categories());
                                            } else {
                                                Toast.makeText(CategoriesActivity.this, "Error al eliminar (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                                            }
                                        }

                                        @Override
                                        public void onFailure(Call<Object> call, Throwable t) {
                                            Toast.makeText(CategoriesActivity.this, "Error de red al eliminar", Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                })
                                .setNegativeButton("Cancelar", null)
                                .show();
                    });

                    actionsRow.addView(btnDelete);
                }

                card.addView(actionsRow);
            }

            list.addView(card);
        }
    }

    private int dpToPx(int dp) {
        return (int) android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }
}
