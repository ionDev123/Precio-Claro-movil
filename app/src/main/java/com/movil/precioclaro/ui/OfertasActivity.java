package com.movil.precioclaro.ui;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.movil.precioclaro.databinding.ActivityOfertasBinding;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class OfertasActivity extends AppCompatActivity {

    private ActivityOfertasBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityOfertasBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.btnCompartirWhatsApp.setOnClickListener(v -> generarYCompartirOferta());
    }

    private void generarYCompartirOferta() {
        int width = 800;
        int height = 800;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        canvas.drawColor(Color.parseColor("#0F0B1F"));

        Paint paint = new Paint();
        paint.setColor(Color.parseColor("#8B5CF6"));
        paint.setTextSize(48);
        paint.setFakeBoldText(true);
        canvas.drawText("PRECIO CLARO", 50, 100, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(36);
        String producto = getIntent().getStringExtra("producto_nombre");
        if (producto == null) producto = "OFERTA DEL DÍA";
        canvas.drawText(producto, 50, 250, paint);

        paint.setColor(Color.parseColor("#10B981"));
        paint.setTextSize(64);
        double precio = getIntent().getDoubleExtra("producto_precio", 12.50);
        canvas.drawText(String.format("¡OFERTA: Bs. %.2f!", precio), 50, 400, paint);

        File imageFile = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Oferta_PrecioClaro.png");
        try {
            FileOutputStream out = new FileOutputStream(imageFile);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.flush();
            out.close();

            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", imageFile);
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/png");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(shareIntent, "Compartir Oferta"));

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al generar imagen de oferta", Toast.LENGTH_SHORT).show();
        }
    }
}
