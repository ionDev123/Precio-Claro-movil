package com.movil.precioclaro.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.movil.precioclaro.R;
import com.movil.precioclaro.api.ApiDtos;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductEditorActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_editor);

        int remoteId = getIntent().getIntExtra("remote_id", 0);
        EditText name = findViewById(R.id.name);
        EditText barcode = findViewById(R.id.barcode);
        EditText category = findViewById(R.id.category);
        EditText supplier = findViewById(R.id.supplier);
        EditText cost = findViewById(R.id.cost);
        EditText price = findViewById(R.id.price);
        EditText margin = findViewById(R.id.margin);
        EditText stock = findViewById(R.id.stock);
        EditText minimum = findViewById(R.id.minimum);

        findViewById(R.id.back).setOnClickListener(v -> finish());
        findViewById(R.id.save).setOnClickListener(v -> {
            try {
                double costo = Double.parseDouble(cost.getText().toString());
                double venta = Double.parseDouble(price.getText().toString());
                double margen = Double.parseDouble(margin.getText().toString());
                int stockInicial = Integer.parseInt(stock.getText().toString());
                int stockMinimo = Integer.parseInt(minimum.getText().toString());

                Map<String, Object> request = new HashMap<>();
                request.put("nombre", name.getText().toString().trim());
                request.put("codigoBarras", barcode.getText().toString().trim());
                request.put("categoria", category.getText().toString().trim());
                request.put("proveedor", supplier.getText().toString().trim());
                request.put("costoPromedio", costo);
                request.put("precio", venta);
                request.put("margen", margen);
                request.put("stock", stockInicial);
                request.put("stockMinimo", stockMinimo);
                request.put("lote", "LOTE-MOVIL");

                Button save = (Button) v;
                save.setEnabled(false);
                Callback<ApiDtos.ProductDto> callback = new Callback<ApiDtos.ProductDto>() {
                    @Override
                    public void onResponse(Call<ApiDtos.ProductDto> call, Response<ApiDtos.ProductDto> response) {
                        save.setEnabled(true);
                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(ProductEditorActivity.this, "Error al guardar (" + response.code() + ")", Toast.LENGTH_LONG).show();
                            return;
                        }
                        Toast.makeText(ProductEditorActivity.this, "Producto confirmado por el servidor", Toast.LENGTH_SHORT).show();
                        finish();
                    }

                    @Override
                    public void onFailure(Call<ApiDtos.ProductDto> call, Throwable error) {
                        save.setEnabled(true);
                        Toast.makeText(ProductEditorActivity.this, "Sin conexión. No se confirmó el producto", Toast.LENGTH_LONG).show();
                    }
                };

                PriceClaroRepository repository = new PriceClaroRepository(getApplication());
                if (remoteId > 0) repository.updateProduct(remoteId, request, callback);
                else repository.createProduct(request, callback);
            } catch (Exception error) {
                Toast.makeText(this, "Completa todos los datos numéricos", Toast.LENGTH_LONG).show();
            }
        });
    }
}
