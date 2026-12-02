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
import com.movil.precioclaro.data.entity.SupplierEntity;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SupplierEditorActivity extends AppCompatActivity {
    private AppDao dao;
    private PriceClaroRepository repository;
    private SupplierEntity existingSupplier = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_supplier_editor);

        dao = AppDatabase.get(getApplication()).dao();
        repository = new PriceClaroRepository(getApplication());

        findViewById(R.id.back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_cancel).setOnClickListener(v -> finish());

        loadExistingSupplierData();
        findViewById(R.id.btn_save_supplier).setOnClickListener(v -> onSaveClicked());
    }

    private void loadExistingSupplierData() {
        int remoteId = getIntent().getIntExtra("remote_id", 0);
        int localId = getIntent().getIntExtra("supplier_id", 0);

        Executors.newSingleThreadExecutor().execute(() -> {
            if (remoteId > 0) {
                existingSupplier = dao.supplierByRemoteId(remoteId);
            }
            if (existingSupplier == null && localId > 0) {
                for (SupplierEntity s : dao.suppliers().getValue() != null ? dao.suppliers().getValue() : java.util.Collections.<SupplierEntity>emptyList()) {
                    if (s.id == localId) { existingSupplier = s; break; }
                }
            }

            if (existingSupplier != null) {
                runOnUiThread(this::populateForm);
            }
        });
    }

    private void populateForm() {
        if (existingSupplier == null) return;

        TextView editorTitle = findViewById(R.id.editor_title);
        EditText nameInput = findViewById(R.id.supplier_name_input);
        EditText phoneInput = findViewById(R.id.supplier_phone_input);
        EditText emailInput = findViewById(R.id.supplier_email_input);
        EditText addressInput = findViewById(R.id.supplier_address_input);
        Button btnSave = findViewById(R.id.btn_save_supplier);

        editorTitle.setText("Editar Proveedor");
        btnSave.setText("Guardar Cambios");
        nameInput.setText(existingSupplier.name != null ? existingSupplier.name : "");
        phoneInput.setText(existingSupplier.phone != null ? existingSupplier.phone : "");
        emailInput.setText(existingSupplier.email != null ? existingSupplier.email : "");
        addressInput.setText(existingSupplier.address != null ? existingSupplier.address : "");
    }

    private void onSaveClicked() {
        EditText nameInput = findViewById(R.id.supplier_name_input);
        EditText phoneInput = findViewById(R.id.supplier_phone_input);
        EditText emailInput = findViewById(R.id.supplier_email_input);
        EditText addressInput = findViewById(R.id.supplier_address_input);
        Button btnSave = findViewById(R.id.btn_save_supplier);

        String name = nameInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String address = addressInput.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || address.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos obligatorios (*)", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSave.setEnabled(false);

        if (existingSupplier != null && existingSupplier.remoteId != null && existingSupplier.remoteId > 0) {
            // Update Supplier
            Map<String, Object> req = new HashMap<>();
            req.put("nombre", name);
            req.put("telefono", phone);
            req.put("email", email);
            req.put("direccion", address);

            ApiClient.get(this).service().updateSupplier(existingSupplier.remoteId, req).enqueue(new Callback<ApiDtos.SupplierDto>() {
                @Override
                public void onResponse(Call<ApiDtos.SupplierDto> call, Response<ApiDtos.SupplierDto> response) {
                    btnSave.setEnabled(true);
                    if (response.isSuccessful()) {
                        Toast.makeText(SupplierEditorActivity.this, "Proveedor actualizado", Toast.LENGTH_SHORT).show();
                        Executors.newSingleThreadExecutor().execute(() -> {
                            existingSupplier.name = name;
                            existingSupplier.phone = phone;
                            existingSupplier.email = email;
                            existingSupplier.address = address;
                            dao.upsertSupplier(existingSupplier);
                        });
                        finish();
                    } else {
                        Toast.makeText(SupplierEditorActivity.this, "Error al actualizar (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ApiDtos.SupplierDto> call, Throwable t) {
                    btnSave.setEnabled(true);
                    Toast.makeText(SupplierEditorActivity.this, "Error de red al actualizar", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // Create Supplier
            repository.createSupplier(name, phone, address, email, new Callback<ApiDtos.SupplierDto>() {
                @Override
                public void onResponse(Call<ApiDtos.SupplierDto> call, Response<ApiDtos.SupplierDto> response) {
                    btnSave.setEnabled(true);
                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(SupplierEditorActivity.this, "Proveedor guardado", Toast.LENGTH_SHORT).show();
                        ApiDtos.SupplierDto dto = response.body();
                        Executors.newSingleThreadExecutor().execute(() -> {
                            SupplierEntity newEntity = new SupplierEntity();
                            newEntity.remoteId = dto.id;
                            newEntity.name = dto.nombre;
                            newEntity.phone = dto.telefono;
                            newEntity.email = dto.email;
                            newEntity.address = dto.direccion;
                            dao.upsertSupplier(newEntity);
                        });
                        finish();
                    } else {
                        Toast.makeText(SupplierEditorActivity.this, "Error al guardar proveedor (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ApiDtos.SupplierDto> call, Throwable t) {
                    btnSave.setEnabled(true);
                    Toast.makeText(SupplierEditorActivity.this, "Error de red al guardar", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
