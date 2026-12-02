package com.movil.precioclaro.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.movil.precioclaro.auth.SessionStore;
import com.movil.precioclaro.data.entity.SupplierEntity;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SuppliersActivity extends SimpleListActivity {
    @Override
    protected String getTitleText() { return "Proveedores"; }

    @Override
    protected void loadContent() {
        PriceClaroRepository repository = new PriceClaroRepository(getApplication());
        String role = new SessionStore(this).role();

        if ("owner".equals(role) || "manager".equals(role)) {
            Button addBtn = new Button(this);
            addBtn.setText("Nuevo proveedor");
            addBtn.setOnClickListener(v -> showAddSupplierDialog(repository));
            addView(addBtn);
        }

        repository.suppliers().observe(this, suppliers -> {
            clearItems();
            if ("owner".equals(role) || "manager".equals(role)) {
                Button addBtn = new Button(this);
                addBtn.setText("Nuevo proveedor");
                addBtn.setOnClickListener(v -> showAddSupplierDialog(repository));
                addView(addBtn);
            }

            if (suppliers == null || suppliers.isEmpty()) {
                addItem("Sin proveedores", "Agrega proveedores para asociar compras e inventario.", "Vacío", "purple");
                return;
            }

            for (SupplierEntity s : suppliers) {
                String title = s.name != null ? s.name : "Proveedor #" + s.id;
                String sub = "Tel: " + (s.phone != null ? s.phone : "-")
                        + "  •  Email: " + (s.email != null ? s.email : "-")
                        + "\nDirección: " + (s.address != null ? s.address : "-");

                addItem(title, sub, "Proveedor", "green");
            }
        });
    }

    private void showAddSupplierDialog(PriceClaroRepository repository) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nuevo Proveedor");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 32, 48, 16);

        EditText name = new EditText(this);
        name.setHint("Nombre del proveedor");
        layout.addView(name);

        EditText phone = new EditText(this);
        phone.setHint("Teléfono");
        phone.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        layout.addView(phone);

        EditText email = new EditText(this);
        email.setHint("Correo electrónico");
        email.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        layout.addView(email);

        EditText address = new EditText(this);
        address.setHint("Dirección");
        layout.addView(address);

        builder.setView(layout);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String n = name.getText().toString().trim();
            String p = phone.getText().toString().trim();
            String e = email.getText().toString().trim();
            String a = address.getText().toString().trim();

            if (n.isEmpty()) {
                Toast.makeText(this, "El nombre es obligatorio", Toast.LENGTH_SHORT).show();
                return;
            }

            repository.createSupplier(n, p, a, e, new Callback<com.movil.precioclaro.api.ApiDtos.SupplierDto>() {
                @Override
                public void onResponse(Call<com.movil.precioclaro.api.ApiDtos.SupplierDto> call, Response<com.movil.precioclaro.api.ApiDtos.SupplierDto> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(SuppliersActivity.this, "Proveedor guardado", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(SuppliersActivity.this, "Error al guardar proveedor", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<com.movil.precioclaro.api.ApiDtos.SupplierDto> call, Throwable t) {
                    Toast.makeText(SuppliersActivity.this, "Sin conexión. No se confirmó el proveedor", Toast.LENGTH_SHORT).show();
                }
            });
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }
}
