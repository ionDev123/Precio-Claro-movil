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

public class ResetPasswordActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        String token = getIntent().getStringExtra("token");
        EditText password = findViewById(R.id.password);
        EditText confirm = findViewById(R.id.confirm_password);
        Button save = findViewById(R.id.save);

        findViewById(R.id.back).setOnClickListener(v -> finish());

        save.setOnClickListener(v -> {
            String pass = password.getText().toString();
            String conf = confirm.getText().toString();

            if (pass.length() < 12) {
                Toast.makeText(this, "La contraseña debe tener al menos 12 caracteres", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!pass.equals(conf)) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
                return;
            }

            save.setEnabled(false);
            Map<String, Object> req = new HashMap<>();
            req.put("token", token != null ? token : "");
            req.put("password", pass);

            ApiClient.get(this).service().resetPasswordWithToken(req).enqueue(new Callback<Object>() {
                @Override
                public void onResponse(Call<Object> call, Response<Object> response) {
                    save.setEnabled(true);
                    if (response.isSuccessful()) {
                        Toast.makeText(ResetPasswordActivity.this, "Contraseña actualizada exitosamente", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(ResetPasswordActivity.this, "Enlace o token inválido o expirado", Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<Object> call, Throwable t) {
                    save.setEnabled(true);
                    Toast.makeText(ResetPasswordActivity.this, "Error de red al actualizar contraseña", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}
