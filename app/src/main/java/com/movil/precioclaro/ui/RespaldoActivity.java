package com.movil.precioclaro.ui;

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
import androidx.lifecycle.ViewModelProvider;

import com.movil.precioclaro.data.AppDatabase;
import com.movil.precioclaro.data.entity.Producto;
import com.movil.precioclaro.databinding.ActivityRespaldoBinding;
import com.movil.precioclaro.viewmodel.ProductoViewModel;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.util.List;

public class RespaldoActivity extends AppCompatActivity {

    private ActivityRespaldoBinding binding;
    private ProductoViewModel viewModel;
    private List<Producto> listaProductosActuales;

    private final ActivityResultLauncher<String> createCsvLauncher = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("text/csv"),
            uri -> {
                if (uri != null) {
                    escribirCSVEnUri(uri);
                }
            });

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
        binding = ActivityRespaldoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(ProductoViewModel.class);
        viewModel.getAllProductos().observe(this, productos -> this.listaProductosActuales = productos);

        binding.btnExportarCSV.setOnClickListener(v -> createCsvLauncher.launch("Inventario_PrecioClaro.csv"));
        binding.btnExportarDB.setOnClickListener(v -> createDbLauncher.launch("PrecioClaro_Backup.db"));
        binding.btnImportarDB.setOnClickListener(v -> openDbLauncher.launch(new String[]{"*/*"}));
    }

    private void escribirCSVEnUri(Uri uri) {
        if (listaProductosActuales == null || listaProductosActuales.isEmpty()) {
            Toast.makeText(this, "No hay productos para exportar", Toast.LENGTH_SHORT).show();
            return;
        }

        try (OutputStream outputStream = getContentResolver().openOutputStream(uri);
             OutputStreamWriter writer = new OutputStreamWriter(outputStream)) {

            writer.append("ID,Nombre,CodigoBarras,Precio,Costo,Vencimiento\n");
            for (Producto p : listaProductosActuales) {
                writer.append(String.valueOf(p.getId())).append(",")
                        .append(p.getNombre()).append(",")
                        .append(p.getCodigoBarras()).append(",")
                        .append(String.valueOf(p.getPrecioActual())).append(",")
                        .append(String.valueOf(p.getCostoPromedio())).append(",")
                        .append(p.getFechaVencimiento()).append("\n");
            }
            writer.flush();
            Toast.makeText(this, "Inventario exportado exitosamente a la ubicación seleccionada", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al guardar el archivo CSV: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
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
