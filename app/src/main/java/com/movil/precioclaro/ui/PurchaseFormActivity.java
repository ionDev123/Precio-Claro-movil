package com.movil.precioclaro.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.movil.precioclaro.R;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PurchaseFormActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_purchase);

        EditText productId = findViewById(R.id.product_id);
        EditText lot = findViewById(R.id.lot);
        EditText date = findViewById(R.id.date);
        EditText quantity = findViewById(R.id.quantity);
        EditText cost = findViewById(R.id.cost);
        EditText invoice = findViewById(R.id.invoice);
        EditText supplier = findViewById(R.id.supplier);

        date.setText(new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()));
        findViewById(R.id.back).setOnClickListener(v -> finish());

        findViewById(R.id.save).setOnClickListener(v -> {
            try {
                int remoteId = Integer.parseInt(productId.getText().toString());
                int cantidad = Integer.parseInt(quantity.getText().toString());
                double costo = Double.parseDouble(cost.getText().toString());
                if (cantidad < 1) throw new IllegalArgumentException();

                Button save = (Button) v;
                save.setEnabled(false);
                new PriceClaroRepository(getApplication()).createPurchase(
                        remoteId,
                        lot.getText().toString().trim(),
                        date.getText().toString().trim(),
                        null,
                        cantidad,
                        costo,
                        invoice.getText().toString().trim(),
                        supplier.getText().toString().trim(),
                        null,
                        new Callback<Object>() {
                            @Override
                            public void onResponse(Call<Object> call, Response<Object> response) {
                                save.setEnabled(true);
                                if (!response.isSuccessful()) {
                                    Toast.makeText(PurchaseFormActivity.this, "Compra rechazada (" + response.code() + ")", Toast.LENGTH_LONG).show();
                                    return;
                                }
                                Toast.makeText(PurchaseFormActivity.this, "Compra confirmada por el servidor", Toast.LENGTH_SHORT).show();
                                finish();
                            }

                            @Override
                            public void onFailure(Call<Object> call, Throwable error) {
                                save.setEnabled(true);
                                Toast.makeText(PurchaseFormActivity.this, "Sin conexión. La compra no fue registrada", Toast.LENGTH_LONG).show();
                            }
                        });
            } catch (Exception error) {
                Toast.makeText(this, "Completa ID, lote, cantidad y costo", Toast.LENGTH_LONG).show();
            }
        });
    }
}
