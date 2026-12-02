package com.movil.precioclaro.ui;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.movil.precioclaro.data.AppDatabase;
import com.movil.precioclaro.data.api.ApiClient;
import com.movil.precioclaro.data.api.InventoryDtos;
import com.movil.precioclaro.data.entity.HistorialPrecio;
import com.movil.precioclaro.data.entity.Producto;
import com.movil.precioclaro.databinding.ActivityRegistroProductoBinding;
import com.movil.precioclaro.viewmodel.ProductoViewModel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class RegistroProductoActivity extends AppCompatActivity {

    private ActivityRegistroProductoBinding binding;
    private ProductoViewModel viewModel;
    private String rutaImagenSeleccionada = "";
    private Uri tempCameraImageUri;
    private String fechaVencimientoSeleccionada = "";

    private final ActivityResultLauncher<Intent> galleryPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        rutaImagenSeleccionada = optimizarYGuardarFoto(selectedImageUri);
                        binding.ivPreviewFoto.setImageURI(Uri.parse(rutaImagenSeleccionada));
                    }
                }
            });

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && tempCameraImageUri != null) {
                    rutaImagenSeleccionada = optimizarYGuardarFoto(tempCameraImageUri);
                    binding.ivPreviewFoto.setImageURI(tempCameraImageUri);
                }
            });

    private final ActivityResultLauncher<Intent> scannerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String codigo = result.getData().getStringExtra("codigo_escaneado");
                    if (codigo != null) {
                        binding.etCodigo.setText(codigo);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityRegistroProductoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(ProductoViewModel.class);

        String codigoPrellenado = getIntent().getStringExtra("codigo_prellenado");
        if (codigoPrellenado != null && !codigoPrellenado.isEmpty()) {
            binding.etCodigo.setText(codigoPrellenado);
        }

        binding.btnEscanearCodigoForm.setOnClickListener(v -> {
            Intent intent = new Intent(this, EscanerActivity.class);
            scannerLauncher.launch(intent);
        });

        binding.etFechaVencimiento.setOnClickListener(v -> mostrarDatePicker());

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                recalcularGananciaLimpia();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        binding.etCosto.addTextChangedListener(watcher);
        binding.etPrecioFinal.addTextChangedListener(watcher);

        binding.btnTomarFoto.setOnClickListener(v -> mostrarOpcionesFoto());

        binding.btnGuardar.setOnClickListener(v -> guardarProducto());
    }

    private void mostrarDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, selectedYear, selectedMonth, selectedDay) -> {
            Calendar selectedDate = Calendar.getInstance();
            selectedDate.set(selectedYear, selectedMonth, selectedDay);
            fechaVencimientoSeleccionada = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(selectedDate.getTime());
            binding.etFechaVencimiento.setText(fechaVencimientoSeleccionada);
        }, year, month, day);

        datePickerDialog.show();
    }

    private void recalcularGananciaLimpia() {
        String costoStr = binding.etCosto.getText() != null ? binding.etCosto.getText().toString().trim() : "";
        String precioStr = binding.etPrecioFinal.getText() != null ? binding.etPrecioFinal.getText().toString().trim() : "";

        if (!costoStr.isEmpty() && !precioStr.isEmpty()) {
            try {
                double costo = Double.parseDouble(costoStr);
                double precio = Double.parseDouble(precioStr);
                double ganancia = precio - costo;
                double margen = costo > 0 ? (ganancia / costo) * 100 : 0;

                binding.tvGananciaLimpiaPreview.setText(String.format(Locale.getDefault(), "Ganancia Estimada: Bs. %.2f por unidad (+%.0f%% Margen)", ganancia, margen));
            } catch (NumberFormatException ignored) {}
        }
    }

    private String optimizarYGuardarFoto(Uri sourceUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(sourceUri);
            Bitmap originalBitmap = BitmapFactory.decodeStream(inputStream);
            if (inputStream != null) inputStream.close();

            if (originalBitmap == null) return sourceUri.toString();

            int width = originalBitmap.getWidth();
            int height = originalBitmap.getHeight();
            int maxDimension = 800;

            if (width > maxDimension || height > maxDimension) {
                float ratio = (float) width / (float) height;
                if (ratio > 1) {
                    width = maxDimension;
                    height = Math.round(maxDimension / ratio);
                } else {
                    height = maxDimension;
                    width = Math.round(maxDimension * ratio);
                }
                originalBitmap = Bitmap.createScaledBitmap(originalBitmap, width, height, true);
            }

            File dir = new File(getFilesDir(), "product_images");
            if (!dir.exists()) dir.mkdirs();

            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            File compressedFile = new File(dir, "IMG_" + timeStamp + ".jpg");

            try (FileOutputStream out = new FileOutputStream(compressedFile)) {
                originalBitmap.compress(Bitmap.CompressFormat.JPEG, 75, out);
                out.flush();
            }

            return Uri.fromFile(compressedFile).toString();
        } catch (Exception e) {
            e.printStackTrace();
            return sourceUri.toString();
        }
    }

    private void mostrarOpcionesFoto() {
        CharSequence[] opciones = {"Tomar Foto con Cámara", "Seleccionar de Galería"};
        new AlertDialog.Builder(this)
                .setTitle("Foto del Producto")
                .setItems(opciones, (dialog, which) -> {
                    if (which == 0) {
                        abrirCamara();
                    } else {
                        abrirGaleria();
                    }
                })
                .show();
    }

    private void abrirCamara() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, 102);
            return;
        }

        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            File imageFile = File.createTempFile("JPEG_" + timeStamp + "_", ".jpg", storageDir);

            tempCameraImageUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    imageFile
            );

            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, tempCameraImageUri);
            cameraLauncher.launch(intent);
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al preparar la cámara", Toast.LENGTH_SHORT).show();
        }
    }

    private void abrirGaleria() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryPickerLauncher.launch(intent);
    }

    private void guardarProducto() {
        String nombre = binding.etNombre.getText() != null ? binding.etNombre.getText().toString().trim() : "";
        String codigo = binding.etCodigo.getText() != null ? binding.etCodigo.getText().toString().trim() : "";
        String precioStr = binding.etPrecioFinal.getText() != null ? binding.etPrecioFinal.getText().toString().trim() : "";
        String costoStr = binding.etCosto.getText() != null ? binding.etCosto.getText().toString().trim() : "";
        boolean esRetornable = binding.switchRetornable.isChecked();

        if (nombre.isEmpty() || precioStr.isEmpty() || costoStr.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese el nombre, precio de compra y precio de venta", Toast.LENGTH_SHORT).show();
            return;
        }

        double precio = Double.parseDouble(precioStr);
        double costo = Double.parseDouble(costoStr);
        double ganancia = precio - costo;
        int margenPorcentaje = costo > 0 ? (int) Math.round((ganancia / costo) * 100) : 30;

        String fechaCaducidad = !fechaVencimientoSeleccionada.isEmpty() ? fechaVencimientoSeleccionada : "Sin vencimiento";

        InventoryDtos.CreateProductRequest request = new InventoryDtos.CreateProductRequest(
                nombre,
                rutaImagenSeleccionada.isEmpty() ? null : rutaImagenSeleccionada,
                "Sin categoría",
                precio,
                costo,
                margenPorcentaje,
                0,
                0,
                "",
                "Sin proveedor",
                codigo.isEmpty() ? "7770000000000" : codigo,
                !fechaVencimientoSeleccionada.isEmpty(),
                fechaVencimientoSeleccionada,
                "verde"
        );

        binding.btnGuardar.setEnabled(false);
        ApiClient.getInstance(this).inventory().createProduct(request).enqueue(new retrofit2.Callback<InventoryDtos.ProductResponse>() {
            @Override
            public void onResponse(retrofit2.Call<InventoryDtos.ProductResponse> call,
                                   retrofit2.Response<InventoryDtos.ProductResponse> response) {
                binding.btnGuardar.setEnabled(true);
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(RegistroProductoActivity.this, "No se pudo crear el producto (" + response.code() + ")", Toast.LENGTH_LONG).show();
                    return;
                }

                InventoryDtos.ProductResponse remoto = response.body();
                Producto producto = new Producto(nombre, 1, remoto.codigoBarras != null ? remoto.codigoBarras : codigo,
                        (int) Math.round(remoto.margen), remoto.precio, remoto.costoPromedio,
                        fechaCaducidad, 0, rutaImagenSeleccionada, esRetornable);
                producto.setRemoteId(remoto.id);
                producto.setStock(remoto.stock);
                producto.setStockMinimo(remoto.stockMinimo);
                producto.setPrecioPromocional(remoto.precioPromocional);
                producto.setFechaInicioPromocion(remoto.fechaInicioPromocion);
                producto.setFechaFinPromocion(remoto.fechaFinPromocion);

                java.util.concurrent.Future<Long> futureId = viewModel.insert(producto);
                String fechaHoy = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    try {
                        long productoId = futureId.get();
                        viewModel.insertHistorial(new HistorialPrecio((int) productoId, remoto.precio, remoto.costoPromedio,
                                remoto.precio - remoto.costoPromedio, fechaHoy));
                    } catch (Exception ignored) {}
                });

                Toast.makeText(RegistroProductoActivity.this, "Producto registrado en el servidor", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(retrofit2.Call<InventoryDtos.ProductResponse> call, Throwable t) {
                binding.btnGuardar.setEnabled(true);
                Toast.makeText(RegistroProductoActivity.this, "Sin conexión. No se guardó hasta confirmar con el servidor", Toast.LENGTH_LONG).show();
            }
        });
    }
}
