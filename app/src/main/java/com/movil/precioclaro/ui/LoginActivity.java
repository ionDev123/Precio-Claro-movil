package com.movil.precioclaro.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.movil.precioclaro.MainActivity;
import com.movil.precioclaro.data.api.ApiClient;
import com.movil.precioclaro.data.api.AuthDtos;
import com.movil.precioclaro.data.auth.SessionStore;
import com.movil.precioclaro.databinding.ActivityLoginBinding;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SessionStore sessionStore = new SessionStore(this);
        if (sessionStore.isAuthenticated()) {
            abrirMain();
            return;
        }

        binding.btnDesbloquear.setOnClickListener(v -> iniciarSesion(sessionStore));
    }

    private void iniciarSesion(SessionStore sessionStore) {
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString() : "";
        if (email.isEmpty() || password.length() < 12) {
            Toast.makeText(this, "Ingresa un correo válido y una contraseña de al menos 12 caracteres", Toast.LENGTH_LONG).show();
            return;
        }

        binding.btnDesbloquear.setEnabled(false);
        ApiClient.getInstance(this).auth().mobileLogin(new AuthDtos.LoginRequest(email, password))
                .enqueue(new Callback<AuthDtos.MobileLoginResponse>() {
                    @Override
                    public void onResponse(Call<AuthDtos.MobileLoginResponse> call, Response<AuthDtos.MobileLoginResponse> response) {
                        binding.btnDesbloquear.setEnabled(true);
                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(LoginActivity.this, response.code() == 429
                                    ? "Demasiados intentos. Espera unos minutos."
                                    : "Correo o contraseña incorrectos.", Toast.LENGTH_LONG).show();
                            return;
                        }
                        AuthDtos.MobileLoginResponse body = response.body();
                        if (body.accessToken == null || body.accessToken.isEmpty() || body.user == null) {
                            Toast.makeText(LoginActivity.this, "Respuesta de sesión inválida", Toast.LENGTH_LONG).show();
                            return;
                        }
                        sessionStore.saveSession(body.accessToken, body.expiresAt, body.user.id, body.user.email, body.user.role);
                        abrirMain();
                    }

                    @Override
                    public void onFailure(Call<AuthDtos.MobileLoginResponse> call, Throwable t) {
                        binding.btnDesbloquear.setEnabled(true);
                        Toast.makeText(LoginActivity.this, "No se pudo conectar con el servidor", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void abrirMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("authenticated", true);
        startActivity(intent);
        finish();
    }
}
