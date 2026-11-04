package com.movil.precioclaro.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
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

import com.movil.precioclaro.data.entity.HistorialPrecio;
import com.movil.precioclaro.data.entity.Producto;
import com.movil.precioclaro.databinding.ActivityDetalleBinding;
import com.movil.precioclaro.viewmodel.ProductoViewModel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DetalleActivity extends AppCompatActivity {

    private ActivityDetalleBinding binding;
    private ProductoViewModel viewModel;
    private int productoId;
    private String nombre;
    private double precio;
    private double costo;
    private String codigo;
    private String vencimiento;
    private String rutaFoto;
    private int estadoAlerta;
    private boolean esRetornable;
    private Uri tempCameraImageUri;

    private final ActivityResultLauncher<Intent> galleryPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        rutaFoto = optimizarYGuardarFoto(selectedImageUri);
                        binding.ivFotoDetalle.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        binding.ivFotoDetalle.setImageURI(Uri.parse(rutaFoto));
                        actualizarFotoEnRoom();
                    }
                }
            });

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && tempCameraImageUri != null) {
                    rutaFoto = optimizarYGuardarFoto(tempCameraImageUri);
                    binding.ivFotoDetalle.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    binding.ivFotoDetalle.setImageURI(tempCameraImageUri);
                    actualizarFotoEnRoom();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityDetalleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(ProductoViewModel.class);

        cargarDatosIntent();

        binding.btnEditarPrecioDetalle.setOnClickListener(v -> mostrarDialogoEditarPrecio());
        binding.btnCambiarFotoDetalle.setOnClickListener(v -> mostrarOpcionesFoto());

        binding.btnVerHistorialDetalle.setOnClickListener(v -> {
            Intent intent = new Intent(this, HistorialProductoActivity.class);
            intent.putExtra("producto_id", productoId);
            intent.putExtra("producto_nombre", nombre);
            startActivity(intent);
        });

        binding.btnEtiquetaDetalle.setOnClickListener(v -> {
            Intent intent = new Intent(this, EtiquetasActivity.class);
            intent.putExtra("producto_nombre", nombre);
            intent.putExtra("producto_precio", precio);
            intent.putExtra("producto_codigo", codigo);
            startActivity(intent);
        });

        binding.btnOfertaDetalle.setOnClickListener(v -> {
            Intent intent = new Intent(this, OfertasActivity.class);
            intent.putExtra("producto_nombre", nombre);
            intent.putExtra("producto_precio", precio);
            startActivity(intent);
        });

        binding.btnEliminarProducto.setOnClickListener(v -> confirmarEliminacionDoble());
    }

    private void cargarDatosIntent() {
        productoId = getIntent().getIntExtra("producto_id", 1);
        nombre = getIntent().getStringExtra("producto_nombre");
        precio = getIntent().getDoubleExtra("producto_precio", 0.0);
        costo = getIntent().getDoubleExtra("producto_costo", 0.0);
        codigo = getIntent().getStringExtra("producto_codigo");
        vencimiento = getIntent().getStringExtra("producto_vencimiento");
        rutaFoto = getIntent().getStringExtra("producto_foto");
        estadoAlerta = getIntent().getIntExtra("producto_alerta", 0);
        esRetornable = getIntent().getBooleanExtra("producto_retornable", false);

        binding.tvNombreDetalle.setText(nombre != null ? nombre : "Producto");
        binding.tvPrecioDetalle.setText(String.format(Locale.getDefault(), "Bs. %.2f", precio));
        binding.tvCostoDetalle.setText(String.format(Locale.getDefault(), "Bs. %.2f", costo));
        binding.tvCodigoDetalle.setText("Código: " + (codigo != null && !codigo.isEmpty() ? codigo : "Sin código"));
        binding.tvVencimientoDetalle.setText("Fecha de Caducidad: " + (vencimiento != null ? vencimiento : "Sin fecha"));

        // Cargar foto
        if (rutaFoto != null && !rutaFoto.isEmpty()) {
            try {
                Uri uri = Uri.parse(rutaFoto);
                if ("file".equals(uri.getScheme()) || uri.getScheme() == null) {
                    File file = new File(uri.getPath() != null ? uri.getPath() : rutaFoto);
                    if (file.exists()) {
                        binding.ivFotoDetalle.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        binding.ivFotoDetalle.setImageURI(Uri.fromFile(file));
                    }
                } else {
                    binding.ivFotoDetalle.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    binding.ivFotoDetalle.setImageURI(uri);
                }
            } catch (Exception ignored) {}
        }

        // Ganancia y Margen
        double ganancia = precio - costo;
        double margen = precio > 0 ? (ganancia / precio) * 100 : 0;
        binding.tvGananciaDetalle.setText(String.format(Locale.getDefault(), "Ganancia Limpia: Bs. %.2f por unidad (+%.0f%% Margen)", ganancia, margen));

        // Badges
        if (esRetornable) {
            binding.tvRetornableBadgeDetalle.setVisibility(View.VISIBLE);
        } else {
            binding.tvRetornableBadgeDetalle.setVisibility(View.GONE);
        }

        if (estadoAlerta == 2) {
            binding.tvAlertaBadgeDetalle.setText("Caducado / Urgente");
            binding.tvAlertaBadgeDetalle.setBackgroundColor(Color.parseColor("#F87171"));
        } else if (estadoAlerta == 1) {
            binding.tvAlertaBadgeDetalle.setText("Próximo a vencer");
            binding.tvAlertaBadgeDetalle.setBackgroundColor(Color.parseColor("#FBBF24"));
        } else {
            binding.tvAlertaBadgeDetalle.setText("Sin Riesgo");
            binding.tvAlertaBadgeDetalle.setBackgroundColor(Color.parseColor("#34D399"));
        }
    }

    private void mostrarOpcionesFoto() {
        CharSequence[] opciones = {"Tomar Foto con Cámara", "Seleccionar de Galería"};
        new AlertDialog.Builder(this)
                .setTitle("Cambiar Fotografía")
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

    private void actualizarFotoEnRoom() {
        viewModel.getAllProductos().observe(this, productos -> {
            if (productos != null) {
                for (Producto p : productos) {
                    if (p.getId() == productoId || p.getNombre().equals(nombre)) {
                        p.setRutaImagen(rutaFoto);
                        viewModel.insert(p);
                        break;
                    }
                }
            }
        });
        Toast.makeText(this, "Fotografía actualizada exitosamente", Toast.LENGTH_SHORT).show();
    }

    private void mostrarDialogoEditarPrecio() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Actualizar Precio de Venta");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final EditText etNuevoPrecio = new EditText(this);
        etNuevoPrecio.setHint("Nuevo Precio de Venta (Bs.)");
        etNuevoPrecio.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etNuevoPrecio.setText(String.valueOf(precio));
        layout.addView(etNuevoPrecio);

        builder.setView(layout);

        builder.setPositiveButton("Actualizar Precio", (dialog, which) -> {
            String nuevoPrecioStr = etNuevoPrecio.getText().toString().trim();
            if (nuevoPrecioStr.isEmpty()) {
                Toast.makeText(this, "Ingrese un precio válido", Toast.LENGTH_SHORT).show();
                return;
            }

            double nuevoPrecio = Double.parseDouble(nuevoPrecioStr);
            precio = nuevoPrecio;
            binding.tvPrecioDetalle.setText(String.format(Locale.getDefault(), "Bs. %.2f", precio));

            double nuevaGanancia = precio - costo;
            double nuevoMargen = precio > 0 ? (nuevaGanancia / precio) * 100 : 0;
            binding.tvGananciaDetalle.setText(String.format(Locale.getDefault(), "Ganancia Limpia: Bs. %.2f por unidad (+%.0f%% Margen)", nuevaGanancia, nuevoMargen));

            // Actualizar en Room y registrar historial
            viewModel.getAllProductos().observe(this, productos -> {
                if (productos != null) {
                    for (Producto p : productos) {
                        if (p.getId() == productoId || p.getNombre().equals(nombre)) {
                            p.setPrecioActual(precio);
                            viewModel.insert(p);
                            break;
                        }
                    }
                }
            });

            String fechaHoy = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            viewModel.insertHistorial(new HistorialPrecio(productoId > 0 ? productoId : 1, precio, costo, nuevaGanancia, fechaHoy));

            Toast.makeText(this, "Precio actualizado y registrado en historial", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void confirmarEliminacionDoble() {
        new AlertDialog.Builder(this)
                .setTitle("⚠️ Eliminar Producto")
                .setMessage("¿Estás seguro de eliminar '" + nombre + "' del inventario?")
                .setPositiveButton("Sí, Continuar", (dialog1, which1) -> {
                    new AlertDialog.Builder(this)
                            .setTitle("🛑 ¡Última Advertencia!")
                            .setMessage("Esta acción es irreversible y borrará el producto permanentemente. ¿Deseas proceder?")
                            .setPositiveButton("Sí, Eliminar Definitivamente", (dialog2, which2) -> {
                                viewModel.getAllProductos().observe(this, productos -> {
                                    if (productos != null) {
                                        for (Producto p : productos) {
                                            if (p.getId() == productoId || p.getNombre().equals(nombre)) {
                                                viewModel.deleteProducto(p);
                                                break;
                                            }
                                        }
                                    }
                                });
                                Toast.makeText(this, "Producto eliminado permanentemente", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .setNegativeButton("Cancelar", null)
                            .show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
