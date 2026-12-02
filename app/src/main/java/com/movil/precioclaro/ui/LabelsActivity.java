package com.movil.precioclaro.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.PrintManager;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.movil.precioclaro.R;
import com.movil.precioclaro.auth.SessionStore;
import com.movil.precioclaro.data.entity.ProductEntity;
import com.movil.precioclaro.data.repository.PriceClaroRepository;
import com.movil.precioclaro.utils.BarcodeEncoder;

import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

public class LabelsActivity extends AppCompatActivity {
    private PriceClaroRepository repository;
    private SessionStore session;
    private List<ProductEntity> productList = new ArrayList<>();
    private ProductEntity selectedProduct = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_labels);

        session = new SessionStore(this);
        repository = new PriceClaroRepository(getApplication());

        findViewById(R.id.back).setOnClickListener(v -> finish());

        String role = session.role();
        if ("staff".equals(role)) {
            findViewById(R.id.restricted_notice).setVisibility(View.VISIBLE);
            findViewById(R.id.label_config_card).setVisibility(View.GONE);
            findViewById(R.id.preview_container).setVisibility(View.GONE);
        } else {
            setupConfig();
        }

        observeProducts();
    }

    private void setupConfig() {
        Spinner productSpinner = findViewById(R.id.product_spinner);
        Spinner sizeSpinner = findViewById(R.id.size_spinner);
        EditText quantityInput = findViewById(R.id.quantity_input);
        TextView previewTitle = findViewById(R.id.preview_title);
        TextView previewPrice = findViewById(R.id.preview_price);
        TextView previewCode = findViewById(R.id.preview_code);
        ImageView previewBarcode = findViewById(R.id.preview_barcode);
        Button btnPrint = findViewById(R.id.btn_print);

        String[] sizes = new String[]{"Pequeña (16 x 22 mm - 4 por fila)", "Mediana (30 x 40 mm - 2 por fila)", "Grande (50 x 70 mm - 1 por fila)"};
        ArrayAdapter<String> sizeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sizes);
        sizeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sizeSpinner.setAdapter(sizeAdapter);

        productSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < productList.size()) {
                    selectedProduct = productList.get(position);
                    previewTitle.setText(selectedProduct.name != null ? selectedProduct.name : "Producto #" + selectedProduct.id);
                    previewPrice.setText("Bs. " + String.format(java.util.Locale.getDefault(), "%.2f", selectedProduct.price));

                    String code = selectedProduct.barcode != null && !selectedProduct.barcode.trim().isEmpty() ? selectedProduct.barcode.trim() : "0000" + selectedProduct.id;
                    previewCode.setText("CÓD: " + code);

                    if (previewBarcode != null) {
                        Bitmap barcodeImg = BarcodeEncoder.createBarcode(code, 400, 100);
                        previewBarcode.setImageBitmap(barcodeImg);
                        previewBarcode.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnPrint.setOnClickListener(v -> {
            if (selectedProduct == null) {
                Toast.makeText(this, "Selecciona un producto", Toast.LENGTH_SHORT).show();
                return;
            }

            String qtyStr = quantityInput.getText().toString().trim();
            int qty = qtyStr.isEmpty() ? 1 : Integer.parseInt(qtyStr);
            if (qty < 1 || qty > 50) {
                Toast.makeText(this, "Ingresa una cantidad de copias válida entre 1 y 50", Toast.LENGTH_SHORT).show();
                return;
            }

            String size = (String) sizeSpinner.getSelectedItem();
            printLabels(selectedProduct, qty, size);
        });
    }

    private void printLabels(ProductEntity product, int totalCopies, String sizeName) {
        PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
        if (printManager == null) {
            Toast.makeText(this, "Servicio de impresión no disponible en este dispositivo", Toast.LENGTH_SHORT).show();
            return;
        }

        final int labelsPerPage;
        final int pageWidthPt;
        final int pageHeightPt;

        if (sizeName.startsWith("Pequeña")) { // 4 labels in 2x2 grid
            labelsPerPage = 4;
            pageWidthPt = 226;  // ~80mm horizontal roll
            pageHeightPt = 99;  // ~35mm roll step
        } else if (sizeName.startsWith("Mediana")) { // 2 labels side-by-side
            labelsPerPage = 2;
            pageWidthPt = 226;  // ~80mm horizontal roll
            pageHeightPt = 85;  // ~30mm roll step
        } else { // Grande: 1 full label per roll row
            labelsPerPage = 1;
            pageWidthPt = 198;  // ~70mm horizontal roll
            pageHeightPt = 142; // ~50mm roll step
        }

        final int totalPages = (int) Math.ceil((double) totalCopies / labelsPerPage);
        final String jobName = "Etiquetas_Termicas_" + (product.name != null ? product.name.replaceAll("\\s+", "_") : "Producto");

        printManager.print(jobName, new PrintDocumentAdapter() {
            private android.graphics.pdf.PdfDocument pdfDocument;

            @Override
            public void onLayout(PrintAttributes oldAttributes, PrintAttributes newAttributes, CancellationSignal cancellationSignal, LayoutResultCallback callback, Bundle extras) {
                pdfDocument = new android.graphics.pdf.PdfDocument();
                if (cancellationSignal.isCanceled()) {
                    callback.onLayoutCancelled();
                    return;
                }

                PrintDocumentInfo info = new PrintDocumentInfo.Builder(jobName + ".pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(totalPages)
                        .build();

                callback.onLayoutFinished(info, true);
            }

            @Override
            public void onWrite(PageRange[] pages, ParcelFileDescriptor destination, CancellationSignal cancellationSignal, WriteResultCallback callback) {
                String code = product.barcode != null && !product.barcode.trim().isEmpty() ? product.barcode.trim() : "0000" + product.id;
                Bitmap barcodeBitmap = BarcodeEncoder.createBarcode(code, 300, 80);

                int remainingCopies = totalCopies;

                for (int p = 0; p < totalPages; p++) {
                    if (cancellationSignal.isCanceled()) {
                        callback.onWriteCancelled();
                        return;
                    }

                    android.graphics.pdf.PdfDocument.PageInfo pageInfo = new android.graphics.pdf.PdfDocument.PageInfo.Builder(pageWidthPt, pageHeightPt, p + 1).create();
                    android.graphics.pdf.PdfDocument.Page page = pdfDocument.startPage(pageInfo);

                    Canvas canvas = page.getCanvas();
                    canvas.drawColor(Color.WHITE);

                    Paint paint = new Paint();
                    paint.setColor(Color.BLACK);
                    paint.setAntiAlias(true);

                    int labelsInThisPage = Math.min(remainingCopies, labelsPerPage);

                    if (labelsPerPage == 1) { // Grande: 1 full width label
                        drawSingleThermalLabel(canvas, paint, product, code, barcodeBitmap, 2, 2, pageWidthPt - 4, pageHeightPt - 4);
                    } else if (labelsPerPage == 2) { // Mediana: 2 side-by-side
                        float labelW = (pageWidthPt - 8) / 2f;
                        float labelH = pageHeightPt - 4;
                        for (int i = 0; i < labelsInThisPage; i++) {
                            float x = 2 + i * (labelW + 4);
                            drawSingleThermalLabel(canvas, paint, product, code, barcodeBitmap, x, 2, labelW, labelH);
                        }
                    } else if (labelsPerPage == 4) { // Pequeña: 2x2 grid
                        float labelW = (pageWidthPt - 8) / 2f;
                        float labelH = (pageHeightPt - 8) / 2f;
                        for (int i = 0; i < labelsInThisPage; i++) {
                            int col = i % 2;
                            int row = i / 2;
                            float x = 2 + col * (labelW + 4);
                            float y = 2 + row * (labelH + 4);
                            drawSingleThermalLabel(canvas, paint, product, code, barcodeBitmap, x, y, labelW, labelH);
                        }
                    }

                    remainingCopies -= labelsInThisPage;
                    pdfDocument.finishPage(page);
                }

                try (FileOutputStream out = new FileOutputStream(destination.getFileDescriptor())) {
                    pdfDocument.writeTo(out);
                    callback.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
                } catch (Exception e) {
                    callback.onWriteFailed(e.getMessage());
                } finally {
                    pdfDocument.close();
                }
            }
        }, null);
    }

    private void drawSingleThermalLabel(Canvas canvas, Paint paint, ProductEntity product, String code, Bitmap barcodeBitmap, float x, float y, float w, float h) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(0.5f);
        paint.setColor(Color.BLACK);
        canvas.drawRect(x, y, x + w, y + h, paint);

        paint.setStyle(Paint.Style.FILL);

        // Product Name
        paint.setTextSize(Math.max(6f, h * 0.16f));
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        String nameStr = product.name != null ? product.name.trim() : "Producto";
        if (nameStr.length() > 16) nameStr = nameStr.substring(0, 14) + "..";
        canvas.drawText(nameStr, x + 3, y + h * 0.22f, paint);

        // Price
        paint.setTextSize(Math.max(7.5f, h * 0.20f));
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("Bs. " + String.format(java.util.Locale.getDefault(), "%.2f", product.price), x + 3, y + h * 0.46f, paint);

        // Barcode Image
        if (barcodeBitmap != null) {
            float bW = w - 6;
            float bH = h * 0.35f;
            float bX = x + 3;
            float bY = y + h * 0.52f;

            Bitmap scaledBarcode = Bitmap.createScaledBitmap(barcodeBitmap, (int) Math.max(20, bW), (int) Math.max(10, bH), false);
            canvas.drawBitmap(scaledBarcode, bX, bY, paint);
        }

        // Code String
        paint.setTextSize(Math.max(5f, h * 0.11f));
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        canvas.drawText("CÓD: " + code, x + 3, y + h - 2, paint);
    }

    private void observeProducts() {
        Spinner spinner = findViewById(R.id.product_spinner);
        repository.allProducts().observe(this, products -> {
            if (products == null) return;
            productList = products;

            List<String> names = new ArrayList<>();
            for (ProductEntity p : products) {
                names.add(p.name != null ? p.name : "Producto #" + p.id);
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            if (spinner != null) spinner.setAdapter(adapter);
        });
    }
}
