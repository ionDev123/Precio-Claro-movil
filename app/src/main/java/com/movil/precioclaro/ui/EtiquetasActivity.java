package com.movil.precioclaro.ui;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.os.Environment;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.movil.precioclaro.databinding.ActivityEtiquetasBinding;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class EtiquetasActivity extends AppCompatActivity {

    private ActivityEtiquetasBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityEtiquetasBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.btnGenerarPDF.setOnClickListener(v -> generarPDF());
    }

    private void generarPDF() {
        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create(); // A4
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        paint.setColor(Color.parseColor("#8B5CF6"));
        paint.setTextSize(24);
        paint.setFakeBoldText(true);
        canvas.drawText("PRECIO CLARO - ETIQUETAS DE ESTANTE", 40, 50, paint);

        paint.setColor(Color.BLACK);
        paint.setTextSize(16);
        paint.setFakeBoldText(false);

        String producto = getIntent().getStringExtra("producto_nombre");
        double precio = getIntent().getDoubleExtra("producto_precio", 12.50);

        if (producto == null) producto = "Arroz Gran Grano 1kg";

        canvas.drawRect(40, 80, 280, 200, paint);
        paint.setColor(Color.WHITE);
        canvas.drawRect(42, 82, 278, 198, paint);

        paint.setColor(Color.BLACK);
        paint.setTextSize(18);
        canvas.drawText(producto, 50, 110, paint);
        paint.setTextSize(28);
        paint.setColor(Color.parseColor("#8B5CF6"));
        canvas.drawText(String.format("Bs. %.2f", precio), 50, 160, paint);

        pdfDocument.finishPage(page);

        File pdfFile = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Etiquetas_PrecioClaro.pdf");
        try {
            pdfDocument.writeTo(new FileOutputStream(pdfFile));
            Toast.makeText(this, "PDF Guardado en: " + pdfFile.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al generar PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        pdfDocument.close();
    }
}
