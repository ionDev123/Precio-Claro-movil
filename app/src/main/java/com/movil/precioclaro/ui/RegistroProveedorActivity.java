package com.movil.precioclaro.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.movil.precioclaro.data.entity.Proveedor;
import com.movil.precioclaro.databinding.ActivityRegistroProveedorBinding;
import com.movil.precioclaro.viewmodel.ProductoViewModel;

public class RegistroProveedorActivity extends AppCompatActivity {

    private ActivityRegistroProveedorBinding binding;
    private ProductoViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityRegistroProveedorBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(ProductoViewModel.class);

        binding.btnGuardarProveedor.setOnClickListener(v -> guardarProveedor());
    }

    private void guardarProveedor() {
        String nombre = binding.etNombreProveedor.getText() != null ? binding.etNombreProveedor.getText().toString().trim() : "";
        String telefono = binding.etTelefono.getText() != null ? binding.etTelefono.getText().toString().trim() : "";

        if (nombre.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese el nombre del proveedor", Toast.LENGTH_SHORT).show();
            return;
        }

        Proveedor proveedor = new Proveedor(nombre, telefono, "", "", "Preventista registrado");
        viewModel.insertProveedor(proveedor);

        Toast.makeText(this, "Proveedor guardado exitosamente", Toast.LENGTH_SHORT).show();
        finish();
    }
}
