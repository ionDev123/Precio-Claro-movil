package com.movil.precioclaro.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.movil.precioclaro.R;
import com.movil.precioclaro.api.ApiClient;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForgotPasswordActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        EditText email = findViewById(R.id.email);
        Button send = findViewById(R.id.send);

        findViewById(R.id.back).setOnClickListener(v -> finish());

        send.setOnClickListener(v -> {
            String mail = email.getText().toString().trim().toLowerCase();
            if (!mail.contains("@") || mail.length() > 254) {
                Toast.makeText(this, "Ingresa un correo electrónico válido", Toast.LENGTH_SHORT).show();
                return;
            }

            send.setEnabled(false);
            Map<String, Object> req = new HashMap<>();
            req.put("email", mail);

            ApiClient.get(this).service().forgotPassword(req).enqueue(new Callback<Object>() {
                @Override
                public void onResponse(Call<Object> call, Response<Object> response) {
                    send.setEnabled(true);
                    Toast.makeText(ForgotPasswordActivity.this, "Si el correo está registrado, recibirás un enlace de recuperación.", Toast.LENGTH_LONG).show();
                    finish();
                }

                @Override
                public void onFailure(Call<Object> call, Throwable t) {
                    send.setEnabled(true);
                    Toast.makeText(ForgotPasswordActivity.this, "Si el correo está registrado, recibirás un enlace de recuperación.", Toast.LENGTH_LONG).show();
                    finish();
                }
            });
        });
    }
}
