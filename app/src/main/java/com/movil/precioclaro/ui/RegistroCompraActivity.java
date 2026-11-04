package com.movil.precioclaro.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.movil.precioclaro.data.entity.Compra;
import com.movil.precioclaro.databinding.ActivityRegistroCompraBinding;
import com.movil.precioclaro.viewmodel.ProductoViewModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RegistroCompraActivity extends AppCompatActivity {

    private ActivityRegistroCompraBinding binding;
    private ProductoViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityRegistroCompraBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(ProductoViewModel.class);

        binding.btnGuardar.setOnClickListener(v -> guardarCompra());
    }

    private void guardarCompra() {
        String lote = binding.etLote.getText() != null ? binding.etLote.getText().toString().trim() : "";
        String costoStr = binding.etCostoUnitario.getText() != null ? binding.etCostoUnitario.getText().toString().trim() : "";
        String vencimiento = binding.etVencimiento.getText() != null ? binding.etVencimiento.getText().toString().trim() : "";

        if (lote.isEmpty() || costoStr.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese lote y costo unitario", Toast.LENGTH_SHORT).show();
            return;
        }

        double costo = Double.parseDouble(costoStr);
        String hoy = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        Compra compra = new Compra(1, lote, hoy, vencimiento.isEmpty() ? hoy : vencimiento, costo);
        viewModel.insertCompra(compra);

        Toast.makeText(this, "Compra registrada exitosamente", Toast.LENGTH_SHORT).show();
        finish();
    }
}
