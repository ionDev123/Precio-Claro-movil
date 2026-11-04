package com.movil.precioclaro.ui;

import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.movil.precioclaro.data.AppDatabase;
import com.movil.precioclaro.databinding.ActivityConfiguracionBinding;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class ConfiguracionActivity extends AppCompatActivity {

    private ActivityConfiguracionBinding binding;

    private final ActivityResultLauncher<String> createDbLauncher = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("application/octet-stream"),
            uri -> {
                if (uri != null) {
                    exportarBaseDeDatosAUri(uri);
                }
            });

    private final ActivityResultLauncher<String[]> openDbLauncher = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            uri -> {
                if (uri != null) {
                    importarBaseDeDatosDesdeUri(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityConfiguracionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        SharedPreferences prefs = getSharedPreferences("precio_claro_config", MODE_PRIVATE);
        binding.etNombreTienda.setText(prefs.getString("nombre_tienda", "Tienda Precio Claro"));
        binding.etDiasAlerta.setText(String.valueOf(prefs.getInt("dias_alerta", 7)));
        binding.switchBiometrico.setChecked(prefs.getBoolean("biometric_enabled", false));

        binding.btnExportarDBConfig.setOnClickListener(v -> createDbLauncher.launch("PrecioClaro_Backup.db"));
        binding.btnImportarDBConfig.setOnClickListener(v -> openDbLauncher.launch(new String[]{"*/*"}));

        binding.btnGuardarConfig.setOnClickListener(v -> {
            String nombreTienda = binding.etNombreTienda.getText() != null ? binding.etNombreTienda.getText().toString() : "Tienda Precio Claro";
            int dias = binding.etDiasAlerta.getText() != null && !binding.etDiasAlerta.getText().toString().isEmpty()
                    ? Integer.parseInt(binding.etDiasAlerta.getText().toString()) : 7;
            boolean biometrico = binding.switchBiometrico.isChecked();

            prefs.edit()
                    .putString("nombre_tienda", nombreTienda)
                    .putInt("dias_alerta", dias)
                    .putBoolean("biometric_enabled", biometrico)
                    .apply();

            Toast.makeText(this, "Configuración guardada exitosamente", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void exportarBaseDeDatosAUri(Uri uri) {
        try {
            File currentDb = getDatabasePath("precio_claro_db");
            if (!currentDb.exists()) {
                Toast.makeText(this, "Base de datos no encontrada", Toast.LENGTH_SHORT).show();
                return;
            }

            try (InputStream in = new FileInputStream(currentDb);
                 OutputStream out = getContentResolver().openOutputStream(uri)) {
                byte[] buffer = new byte[1024];
                int length;
                while ((length = in.read(buffer)) > 0) {
                    out.write(buffer, 0, length);
                }
                out.flush();
                Toast.makeText(this, "Copia de base de datos exportada exitosamente", Toast.LENGTH_LONG).show();
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al exportar base de datos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void importarBaseDeDatosDesdeUri(Uri uri) {
        try {
            AppDatabase.getDatabase(this).close();

            File currentDb = getDatabasePath("precio_claro_db");

            try (InputStream in = getContentResolver().openInputStream(uri);
                 OutputStream out = new FileOutputStream(currentDb)) {
                byte[] buffer = new byte[1024];
                int length;
                while ((length = in.read(buffer)) > 0) {
                    out.write(buffer, 0, length);
                }
                out.flush();
                Toast.makeText(this, "Base de datos importada exitosamente. Por favor reinicie la aplicación.", Toast.LENGTH_LONG).show();
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al importar base de datos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
