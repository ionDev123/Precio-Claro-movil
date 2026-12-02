package com.movil.precioclaro.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import com.movil.precioclaro.R;
import com.movil.precioclaro.api.ApiClient;
import com.movil.precioclaro.api.ApiDtos;
import com.movil.precioclaro.auth.SessionStore;

import java.util.concurrent.Executor;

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
            promptBiometricAuthentication(session);
            return;
        }

        setupStandardLoginForm(session);
    }

    private void promptBiometricAuthentication(SessionStore session) {
        BiometricManager biometricManager = BiometricManager.from(this);
        int canAuthenticate = biometricManager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG | BiometricManager.Authenticators.DEVICE_CREDENTIAL
        );

        if (canAuthenticate == BiometricManager.BIOMETRIC_SUCCESS) {
            showBiometricUnlockFallback(session);

            Executor executor = ContextCompat.getMainExecutor(this);
            BiometricPrompt biometricPrompt = new BiometricPrompt(this, executor,
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                            super.onAuthenticationSucceeded(result);
                            abrirPrincipal();
                        }

                        @Override
                        public void onAuthenticationError(int errorCode, CharSequence errString) {
                            super.onAuthenticationError(errorCode, errString);
                        }

                        @Override
                        public void onAuthenticationFailed() {
                            super.onAuthenticationFailed();
                        }
                    });

            BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Autenticación de Seguridad")
                    .setSubtitle("Confirma tu huella o PIN para acceder a Precio Claro")
                    .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG | BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                    .build();

            biometricPrompt.authenticate(promptInfo);
        } else {
            // Hardware doesn't have biometrics/PIN configured, proceed to main screen
            abrirPrincipal();
        }
    }

    private void showBiometricUnlockFallback(SessionStore session) {
        View loginCard = findViewById(R.id.login_card);
        View unlockContainer = findViewById(R.id.unlock_fallback_container);

        if (loginCard != null) loginCard.setVisibility(View.GONE);
        if (unlockContainer != null) {
            unlockContainer.setVisibility(View.VISIBLE);
            Button btnRetry = findViewById(R.id.btn_retry_biometric);
            Button btnLogout = findViewById(R.id.btn_logout_biometric);

            if (btnRetry != null) btnRetry.setOnClickListener(v -> promptBiometricAuthentication(session));
            if (btnLogout != null) {
                btnLogout.setOnClickListener(v -> {
                    session.clear();
                    unlockContainer.setVisibility(View.GONE);
                    if (loginCard != null) loginCard.setVisibility(View.VISIBLE);
                    setupStandardLoginForm(session);
                });
            }
        }
    }

    private void setupStandardLoginForm(SessionStore session) {
        EditText email = findViewById(R.id.email);
        EditText password = findViewById(R.id.password);
        Button login = findViewById(R.id.login);
        ImageView btnTogglePass = findViewById(R.id.btn_toggle_password);

        if (btnTogglePass != null && password != null) {
            final boolean[] isVisible = {false};
            btnTogglePass.setOnClickListener(v -> {
                isVisible[0] = !isVisible[0];
                if (isVisible[0]) {
                    password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                    btnTogglePass.setAlpha(1.0f);
                } else {
                    password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    btnTogglePass.setAlpha(0.5f);
                }
                password.setSelection(password.getText().length());
            });
        }

        View forgotPass = findViewById(R.id.forgot_password);
        if (forgotPass != null) {
            forgotPass.setOnClickListener(v -> startActivity(new Intent(this, ForgotPasswordActivity.class)));
        }

        if (login != null) {
            View progressContainer = findViewById(R.id.login_progress_container);

            login.setOnClickListener(view -> {
                String correo = email != null ? email.getText().toString().trim().toLowerCase() : "";
                String clave = password != null ? password.getText().toString() : "";
                if (!correo.contains("@") || clave.length() < 6) {
                    Toast.makeText(this, "Correo y contraseña inválidos", Toast.LENGTH_LONG).show();
                    return;
                }

                login.setVisibility(View.GONE);
                if (progressContainer != null) progressContainer.setVisibility(View.VISIBLE);

                ApiClient.get(this).service().login(new ApiDtos.LoginRequest(correo, clave))
                        .enqueue(new Callback<ApiDtos.LoginResponse>() {
                            @Override
                            public void onResponse(Call<ApiDtos.LoginResponse> call, Response<ApiDtos.LoginResponse> response) {
                                if (progressContainer != null) progressContainer.setVisibility(View.GONE);
                                login.setVisibility(View.VISIBLE);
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
                                if (progressContainer != null) progressContainer.setVisibility(View.GONE);
                                login.setVisibility(View.VISIBLE);
                                login.setEnabled(true);

                                Toast.makeText(LoginActivity.this, "No se pudo conectar con la API", Toast.LENGTH_LONG).show();
                            }
                        });
            });
        }
    }

    private void abrirPrincipal() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
