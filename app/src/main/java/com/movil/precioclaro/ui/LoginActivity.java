package com.movil.precioclaro.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.movil.precioclaro.R;
import com.movil.precioclaro.api.ApiClient;
import com.movil.precioclaro.api.ApiDtos;
import com.movil.precioclaro.auth.SessionStore;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        SessionStore session = new SessionStore(this);
        if (session.isAuthenticated()) {
            abrirPrincipal();
            return;
        }

        EditText email = findViewById(R.id.email);
        EditText password = findViewById(R.id.password);
        Button login = findViewById(R.id.login);

        login.setOnClickListener(view -> {
            String correo = email.getText().toString().trim().toLowerCase();
            String clave = password.getText().toString();
            if (!correo.contains("@") || clave.length() < 12) {
                Toast.makeText(this, "Correo y contraseña inválidos", Toast.LENGTH_LONG).show();
                return;
            }
            login.setEnabled(false);
            ApiClient.get(this).service().login(new ApiDtos.LoginRequest(correo, clave))
                    .enqueue(new Callback<ApiDtos.LoginResponse>() {
                        @Override
                        public void onResponse(Call<ApiDtos.LoginResponse> call, Response<ApiDtos.LoginResponse> response) {
                            login.setEnabled(true);
                            if (!response.isSuccessful() || response.body() == null || response.body().user == null) {
                                Toast.makeText(LoginActivity.this,
                                        response.code() == 429 ? "Demasiados intentos. Espera unos minutos." : "Credenciales incorrectas.",
                                        Toast.LENGTH_LONG).show();
                                return;
                            }
                            ApiDtos.LoginResponse body = response.body();
                            session.save(body.accessToken, body.expiresAt, body.user.id, body.user.email, body.user.role);
                            abrirPrincipal();
                        }

                        @Override
                        public void onFailure(Call<ApiDtos.LoginResponse> call, Throwable error) {
                            login.setEnabled(true);
                            Toast.makeText(LoginActivity.this, "No se pudo conectar con la API", Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }

    private void abrirPrincipal() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
