package com.movil.precioclaro.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.movil.precioclaro.R;
import com.movil.precioclaro.api.ApiClient;
import com.movil.precioclaro.api.ApiDtos;
import com.movil.precioclaro.data.dao.AppDao;
import com.movil.precioclaro.data.db.AppDatabase;
import com.movil.precioclaro.data.entity.CategoryEntity;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoryEditorActivity extends AppCompatActivity {
    private AppDao dao;
    private PriceClaroRepository repository;
    private CategoryEntity existingCategory = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_editor);

        dao = AppDatabase.get(getApplication()).dao();
        repository = new PriceClaroRepository(getApplication());

        findViewById(R.id.back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_cancel).setOnClickListener(v -> finish());

        loadExistingCategoryData();
        findViewById(R.id.btn_save_category).setOnClickListener(v -> onSaveClicked());
    }

    private void loadExistingCategoryData() {
        int remoteId = getIntent().getIntExtra("remote_id", 0);
        int localId = getIntent().getIntExtra("category_id", 0);

        Executors.newSingleThreadExecutor().execute(() -> {
            if (remoteId > 0) {
                existingCategory = dao.categoryByRemoteId(remoteId);
            }
            if (existingCategory == null && localId > 0) {
                for (CategoryEntity c : dao.categories().getValue() != null ? dao.categories().getValue() : java.util.Collections.<CategoryEntity>emptyList()) {
                    if (c.id == localId) { existingCategory = c; break; }
                }
            }

            if (existingCategory != null) {
                runOnUiThread(this::populateForm);
            }
        });
    }

    private void populateForm() {
        if (existingCategory == null) return;

        TextView editorTitle = findViewById(R.id.editor_title);
        EditText nameInput = findViewById(R.id.category_name_input);
        EditText descInput = findViewById(R.id.category_desc_input);
        Button btnSave = findViewById(R.id.btn_save_category);

        editorTitle.setText("Editar Categoría");
        btnSave.setText("Guardar Cambios");
        nameInput.setText(existingCategory.name != null ? existingCategory.name : "");
        descInput.setText(existingCategory.description != null ? existingCategory.description : "");
    }

    private void onSaveClicked() {
        EditText nameInput = findViewById(R.id.category_name_input);
        EditText descInput = findViewById(R.id.category_desc_input);
        Button btnSave = findViewById(R.id.btn_save_category);

        String name = nameInput.getText().toString().trim();
        String desc = descInput.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "El nombre de la categoría es obligatorio", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSave.setEnabled(false);

        if (existingCategory != null && existingCategory.remoteId != null && existingCategory.remoteId > 0) {
            // Update Category
            Map<String, Object> req = new HashMap<>();
            req.put("nombre", name);
            req.put("descripcion", desc);

            ApiClient.get(this).service().updateCategory(existingCategory.remoteId, req).enqueue(new Callback<ApiDtos.CategoryDto>() {
                @Override
                public void onResponse(Call<ApiDtos.CategoryDto> call, Response<ApiDtos.CategoryDto> response) {
                    btnSave.setEnabled(true);
                    if (response.isSuccessful()) {
                        Toast.makeText(CategoryEditorActivity.this, "Categoría actualizada", Toast.LENGTH_SHORT).show();
                        Executors.newSingleThreadExecutor().execute(() -> {
                            existingCategory.name = name;
                            existingCategory.description = desc;
                            dao.upsertCategory(existingCategory);
                        });
                        finish();
                    } else {
                        Toast.makeText(CategoryEditorActivity.this, "Error al actualizar (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ApiDtos.CategoryDto> call, Throwable t) {
                    btnSave.setEnabled(true);
                    Toast.makeText(CategoryEditorActivity.this, "Error de red al actualizar", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // Create Category
            repository.createCategory(name, desc, new Callback<ApiDtos.CategoryDto>() {
                @Override
                public void onResponse(Call<ApiDtos.CategoryDto> call, Response<ApiDtos.CategoryDto> response) {
                    btnSave.setEnabled(true);
                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(CategoryEditorActivity.this, "Categoría guardada", Toast.LENGTH_SHORT).show();
                        ApiDtos.CategoryDto dto = response.body();
                        Executors.newSingleThreadExecutor().execute(() -> {
                            CategoryEntity newEntity = new CategoryEntity();
                            newEntity.remoteId = dto.id;
                            newEntity.name = dto.nombre;
                            newEntity.description = dto.descripcion;
                            dao.upsertCategory(newEntity);
                        });
                        finish();
                    } else {
                        Toast.makeText(CategoryEditorActivity.this, "Error al guardar categoría (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ApiDtos.CategoryDto> call, Throwable t) {
                    btnSave.setEnabled(true);
                    Toast.makeText(CategoryEditorActivity.this, "Error de red al guardar", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
