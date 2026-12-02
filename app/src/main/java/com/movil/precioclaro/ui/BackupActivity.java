package com.movil.precioclaro.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.movil.precioclaro.R;
import com.movil.precioclaro.auth.SessionStore;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

public class BackupActivity extends AppCompatActivity {
    private PriceClaroRepository repository;
    private SessionStore session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_backup);

        session = new SessionStore(this);
        repository = new PriceClaroRepository(getApplication());

        findViewById(R.id.back).setOnClickListener(v -> finish());

        String role = session.role();
        if (!"owner".equals(role)) {
            findViewById(R.id.restricted_notice).setVisibility(View.VISIBLE);
            findViewById(R.id.backup_card).setVisibility(View.GONE);
        } else {
            setupBackupActions();
        }
    }

    private void setupBackupActions() {
        Button btnExport = findViewById(R.id.btn_export_json);
        Button btnReset = findViewById(R.id.btn_reset_demo);

        btnExport.setOnClickListener(v -> {
            btnExport.setEnabled(false);
            repository.synchronize(new PriceClaroRepository.SyncCallback() {
                @Override
                public void onSuccess(int products, int suppliers, int categories) {
                    btnExport.setEnabled(true);
                    Toast.makeText(BackupActivity.this, "Copia de seguridad sincronizada: " + products + " productos.", Toast.LENGTH_LONG).show();
                }

                @Override
                public void onHttpError(int status) {
                    btnExport.setEnabled(true);
                    Toast.makeText(BackupActivity.this, "Error API " + status, Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFailure(String message) {
                    btnExport.setEnabled(true);
                    Toast.makeText(BackupActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnReset.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Restablecer Datos")
                    .setMessage("¿Estás seguro de restablecer los datos de demostración? Esta acción actualizará la base de datos local.")
                    .setPositiveButton("Restablecer", (dialog, which) -> {
                        btnReset.setEnabled(false);
                        repository.synchronize(new PriceClaroRepository.SyncCallback() {
                            @Override
                            public void onSuccess(int p, int s, int c) {
                                btnReset.setEnabled(true);
                                Toast.makeText(BackupActivity.this, "Datos de demostración cargados.", Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onHttpError(int status) {
                                btnReset.setEnabled(true);
                                Toast.makeText(BackupActivity.this, "Error " + status, Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onFailure(String msg) {
                                btnReset.setEnabled(true);
                                Toast.makeText(BackupActivity.this, msg, Toast.LENGTH_SHORT).show();
                            }
                        });
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }
}
