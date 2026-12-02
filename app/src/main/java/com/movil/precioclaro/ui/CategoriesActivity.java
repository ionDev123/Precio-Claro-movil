package com.movil.precioclaro.ui;

import android.app.AlertDialog;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.movil.precioclaro.auth.SessionStore;
import com.movil.precioclaro.data.entity.CategoryEntity;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoriesActivity extends SimpleListActivity {
    @Override
    protected String getTitleText() { return "Categorías"; }

    @Override
    protected void loadContent() {
        PriceClaroRepository repository = new PriceClaroRepository(getApplication());
        String role = new SessionStore(this).role();

        if ("owner".equals(role) || "manager".equals(role)) {
            Button addBtn = new Button(this);
            addBtn.setText("Nueva categoría");
            addBtn.setOnClickListener(v -> showAddCategoryDialog(repository));
            addView(addBtn);
        }

        repository.categories().observe(this, categories -> {
            clearItems();
            if ("owner".equals(role) || "manager".equals(role)) {
                Button addBtn = new Button(this);
                addBtn.setText("Nueva categoría");
                addBtn.setOnClickListener(v -> showAddCategoryDialog(repository));
                addView(addBtn);
            }

            if (categories == null || categories.isEmpty()) {
                addItem("Sin categorías", "Crea categorías para organizar el catálogo.", "Vacío", "purple");
                return;
            }

            for (CategoryEntity c : categories) {
                String title = c.name != null ? c.name : "Categoría #" + c.id;
                String sub = c.description != null && !c.description.isEmpty() ? c.description : "Sin descripción";

                addItem(title, sub, "Categoría", "purple");
            }
        });
    }

    private void showAddCategoryDialog(PriceClaroRepository repository) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nueva Categoría");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 32, 48, 16);

        EditText name = new EditText(this);
        name.setHint("Nombre de la categoría");
        layout.addView(name);

        EditText desc = new EditText(this);
        desc.setHint("Descripción");
        layout.addView(desc);

        builder.setView(layout);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String n = name.getText().toString().trim();
            String d = desc.getText().toString().trim();

            if (n.isEmpty()) {
                Toast.makeText(this, "El nombre es obligatorio", Toast.LENGTH_SHORT).show();
                return;
            }

            repository.createCategory(n, d, new Callback<com.movil.precioclaro.api.ApiDtos.CategoryDto>() {
                @Override
                public void onResponse(Call<com.movil.precioclaro.api.ApiDtos.CategoryDto> call, Response<com.movil.precioclaro.api.ApiDtos.CategoryDto> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(CategoriesActivity.this, "Categoría guardada", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(CategoriesActivity.this, "Error al guardar categoría", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<com.movil.precioclaro.api.ApiDtos.CategoryDto> call, Throwable t) {
                    Toast.makeText(CategoriesActivity.this, "Sin conexión. No se confirmó la categoría", Toast.LENGTH_SHORT).show();
                }
            });
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }
}
