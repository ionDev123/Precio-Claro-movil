package com.movil.precioclaro.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.movil.precioclaro.data.api.ApiClient;
import com.movil.precioclaro.data.api.InventoryDtos;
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

        int productoId = getIntent().getIntExtra("producto_remote_id", 0);
        binding.btnGuardar.setOnClickListener(v -> guardarCompra(productoId));
    }

    private void guardarCompra(int productoId) {
        if (productoId <= 0) {
            Toast.makeText(this, "Selecciona un producto antes de registrar la compra", Toast.LENGTH_SHORT).show();
            return;
        }

        String lote = binding.etLote.getText() != null ? binding.etLote.getText().toString().trim() : "";
        String costoStr = binding.etCostoUnitario.getText() != null ? binding.etCostoUnitario.getText().toString().trim() : "";
        String vencimiento = binding.etVencimiento.getText() != null ? binding.etVencimiento.getText().toString().trim() : "";
        String cantidadStr = binding.etCantidad.getText() != null ? binding.etCantidad.getText().toString().trim() : "";

        if (lote.isEmpty() || costoStr.isEmpty() || cantidadStr.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese lote, costo unitario y cantidad", Toast.LENGTH_SHORT).show();
            return;
        }

        double costo = Double.parseDouble(costoStr);
        String hoy = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        int cantidad;
        try {
            cantidad = Integer.parseInt(cantidadStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Cantidad inválida", Toast.LENGTH_SHORT).show();
            return;
        }
        if (cantidad < 1) {
            Toast.makeText(this, "La cantidad debe ser al menos 1", Toast.LENGTH_SHORT).show();
            return;
        }

        InventoryDtos.PurchaseRequest request = new InventoryDtos.PurchaseRequest(
                productoId,
                lote,
                hoy,
                vencimiento.isEmpty() ? null : vencimiento,
                cantidad,
                costo,
                "",
                "Sin proveedor",
                null
        );

        binding.btnGuardar.setEnabled(false);
        ApiClient.getInstance(this).inventory().purchase(request).enqueue(new retrofit2.Callback<InventoryDtos.PurchaseResponse>() {
            @Override
            public void onResponse(retrofit2.Call<InventoryDtos.PurchaseResponse> call,
                                   retrofit2.Response<InventoryDtos.PurchaseResponse> response) {
                binding.btnGuardar.setEnabled(true);
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(RegistroCompraActivity.this,
                            "No se pudo registrar la compra (" + response.code() + ")",
                            Toast.LENGTH_LONG).show();
                    return;
                }

                Toast.makeText(RegistroCompraActivity.this,
                        "Compra registrada; nuevo stock: " + response.body().stock,
                        Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(retrofit2.Call<InventoryDtos.PurchaseResponse> call, Throwable t) {
                binding.btnGuardar.setEnabled(true);
                Toast.makeText(RegistroCompraActivity.this,
                        "Sin conexión. La compra no fue registrada",
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
