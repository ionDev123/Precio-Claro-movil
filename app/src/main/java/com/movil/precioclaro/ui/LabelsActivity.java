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
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;

import java.io.OutputStream;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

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

        String[] sizes = new String[]{"Pequeña (16 x 22 mm)", "Mediana (30 x 40 mm)", "Grande (50 x 70 mm)"};
        ArrayAdapter<String> sizeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sizes);
        sizeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sizeSpinner.setAdapter(sizeAdapter);

        productSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < productList.size()) {
                    selectedProduct = productList.get(position);
                    previewTitle.setText(selectedProduct.name != null ? selectedProduct.name : "Producto #" + selectedProduct.id);
                    previewPrice.setText("Precio: Bs. " + String.format(java.util.Locale.getDefault(), "%.2f", selectedProduct.price));
                    String code = selectedProduct.barcode != null ? selectedProduct.barcode.trim() : "";
                    previewCode.setText(code.isEmpty() ? "Sin código de barras" : "Código: " + code);
                    Bitmap barcode = createBarcode(code, 900, 180);
                    if (barcode == null) {
                        previewBarcode.setImageDrawable(null);
                        previewBarcode.setVisibility(View.GONE);
                    } else {
                        previewBarcode.setImageBitmap(barcode);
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
            int qty;
            try {
                qty = qtyStr.isEmpty() ? 1 : Integer.parseInt(qtyStr);
            } catch (NumberFormatException error) {
                Toast.makeText(this, "Ingresa una cantidad válida entre 1 y 50", Toast.LENGTH_SHORT).show();
                return;
            }
            if (qty < 1 || qty > 50) {
                Toast.makeText(this, "Ingresa una cantidad de copias válida entre 1 y 50", Toast.LENGTH_SHORT).show();
                return;
            }

            String size = (String) sizeSpinner.getSelectedItem();
            printLabels(selectedProduct, qty, size);
        });
    }

    private void printLabels(ProductEntity product, int copies, String sizeName) {
        PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
        if (printManager == null) {
            Toast.makeText(this, "Servicio de impresión no disponible en este dispositivo", Toast.LENGTH_SHORT).show();
            return;
        }

        String jobName = "Etiquetas_" + (product.name != null ? product.name.replaceAll("\\s+", "_") : "Producto");

        printManager.print(jobName, new PrintDocumentAdapter() {
            private android.graphics.pdf.PdfDocument pdfDocument;
            private int columns;
            private int rows;
            private int pageCount;
            private float labelWidthMm;
            private float labelHeightMm;
            private final float pageWidthMm = 210f;
            private final float pageHeightMm = 297f;
            private final float pageMarginMm = 8f;
            private final float labelGapMm = 2f;

            @Override
            public void onLayout(PrintAttributes oldAttributes, PrintAttributes newAttributes, CancellationSignal cancellationSignal, LayoutResultCallback callback, Bundle extras) {
                pdfDocument = new android.graphics.pdf.PdfDocument();
                if (cancellationSignal.isCanceled()) {
                    callback.onLayoutCancelled();
                    return;
                }

                if (sizeName.startsWith("Pequeña")) {
                    labelWidthMm = 16f;
                    labelHeightMm = 22f;
                } else if (sizeName.startsWith("Mediana")) {
                    labelWidthMm = 40f;
                    labelHeightMm = 25f;
                } else {
                    labelWidthMm = 60f;
                    labelHeightMm = 40f;
                }
                columns = Math.max(1, (int) Math.floor((pageWidthMm - 2 * pageMarginMm + labelGapMm) / (labelWidthMm + labelGapMm)));
                rows = Math.max(1, (int) Math.floor((pageHeightMm - 2 * pageMarginMm + labelGapMm) / (labelHeightMm + labelGapMm)));
                pageCount = (int) Math.ceil(copies / (double) (columns * rows));

                PrintDocumentInfo info = new PrintDocumentInfo.Builder(jobName + ".pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(pageCount)
                        .build();

                callback.onLayoutFinished(info, true);
            }

            @Override
            public void onWrite(PageRange[] pages, ParcelFileDescriptor destination, CancellationSignal cancellationSignal, WriteResultCallback callback) {
                try (FileOutputStream out = new FileOutputStream(destination.getFileDescriptor())) {
                    float pointsPerMm = 72f / 25.4f;
                    int labelsPerPage = columns * rows;
                    for (int pageIndex = 0; pageIndex < pageCount; pageIndex++) {
                        if (cancellationSignal.isCanceled()) {
                            callback.onWriteCancelled();
                            return;
                        }
                        if (!isPageRequested(pages, pageIndex)) continue;

                        android.graphics.pdf.PdfDocument.PageInfo pageInfo = new android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, pageIndex + 1).create();
                        android.graphics.pdf.PdfDocument.Page page = pdfDocument.startPage(pageInfo);
                        Canvas canvas = page.getCanvas();
                        canvas.save();
                        canvas.scale(pointsPerMm, pointsPerMm);
                        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                        paint.setColor(Color.BLACK);
                        paint.setStyle(Paint.Style.STROKE);
                        paint.setStrokeWidth(0.25f);

                        int firstLabel = pageIndex * labelsPerPage;
                        int endLabel = Math.min(copies, firstLabel + labelsPerPage);
                        for (int labelIndex = firstLabel; labelIndex < endLabel; labelIndex++) {
                            int localIndex = labelIndex - firstLabel;
                            float x = pageMarginMm + (localIndex % columns) * (labelWidthMm + labelGapMm);
                            float y = pageMarginMm + (localIndex / columns) * (labelHeightMm + labelGapMm);
                            drawLabel(canvas, paint, product, x, y, labelWidthMm, labelHeightMm, sizeName);
                        }
                        canvas.restore();
                        pdfDocument.finishPage(page);
                    }
                    pdfDocument.writeTo(out);
                    callback.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
                } catch (Exception e) {
                    callback.onWriteFailed(e.getMessage());
                } finally {
                    pdfDocument.close();
                }
            }

            private boolean isPageRequested(PageRange[] requested, int pageIndex) {
                if (requested == null || requested.length == 0) return true;
                for (PageRange range : requested) {
                    if (pageIndex >= range.getStart() && pageIndex <= range.getEnd()) return true;
                }
                return false;
            }

            private void drawLabel(Canvas canvas, Paint paint, ProductEntity item, float x, float y, float width, float height, String format) {
                paint.setColor(Color.BLACK);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(0.25f);
                canvas.drawRect(x, y, x + width, y + height, paint);
                paint.setStyle(Paint.Style.FILL);
                paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
                paint.setColor(Color.BLACK);

                String name = item.name != null ? item.name.trim() : "Producto";
                String barcode = item.barcode != null ? item.barcode.trim() : "";
                float textSize;
                float barcodeTop;
                float barcodeHeight;
                float codeBaseline;
                float priceBaseline;

                if (format.startsWith("Pequeña")) {
                    textSize = 1.65f;
                    barcodeTop = y + 7f;
                    barcodeHeight = 8f;
                    codeBaseline = y + 18.5f;
                    priceBaseline = y + 6f;
                } else if (format.startsWith("Mediana")) {
                    textSize = 2.2f;
                    barcodeTop = y + 6f;
                    barcodeHeight = 9f;
                    codeBaseline = y + 17f;
                    priceBaseline = y + 23.5f;
                } else {
                    textSize = 2.8f;
                    barcodeTop = y + 9f;
                    barcodeHeight = 17f;
                    codeBaseline = y + 29f;
                    priceBaseline = y + 38f;
                }

                paint.setTextSize(textSize);
                String shownName = fitText(name, paint, width - 2f);
                canvas.drawText(shownName, x + width / 2f - paint.measureText(shownName) / 2f, y + (format.startsWith("Pequeña") ? 3f : 4.5f), paint);

                Bitmap barcodeBitmap = createBarcode(barcode, Math.max(200, (int) (width * 40)), Math.max(60, (int) (barcodeHeight * 24)));
                if (barcodeBitmap != null) {
                    paint.setFilterBitmap(false);
                    canvas.drawBitmap(barcodeBitmap, null, new android.graphics.RectF(x + 1f, barcodeTop, x + width - 1f, barcodeTop + barcodeHeight), paint);
                }

                paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
                paint.setTextSize(format.startsWith("Pequeña") ? 1.05f : format.startsWith("Mediana") ? 1.5f : 1.8f);
                String shownCode = barcode.isEmpty() ? "Sin codigo" : barcode;
                shownCode = fitText(shownCode, paint, width - 2f);
                canvas.drawText(shownCode, x + width / 2f - paint.measureText(shownCode) / 2f, codeBaseline, paint);

                if (format.startsWith("Grande")) {
                    paint.setTextSize(1.7f);
                    String lot = "Lote: " + (item.lot != null ? item.lot : "-");
                    canvas.drawText(fitText(lot, paint, width - 2f), x + 1f, y + 33f, paint);
                }

                paint.setColor(Color.parseColor("#7046A6"));
                paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
                paint.setTextSize(format.startsWith("Pequeña") ? 2f : format.startsWith("Mediana") ? 3.2f : 4.8f);
                String price = "Bs. " + String.format(java.util.Locale.getDefault(), "%.2f", item.price);
                canvas.drawText(price, x + width / 2f - paint.measureText(price) / 2f, priceBaseline, paint);
            }
        }, null);
    }

    private String fitText(String value, Paint paint, float maxWidth) {
        String text = value;
        while (text.length() > 1 && paint.measureText(text) > maxWidth) text = text.substring(0, text.length() - 1);
        if (!text.equals(value) && text.length() > 1) text = text.substring(0, text.length() - 1) + "…";
        return text;
    }

    private Bitmap createBarcode(String value, int width, int height) {
        if (value == null || value.trim().isEmpty()) return null;
        String code = value.trim();
        BarcodeFormat format = barcodeFormat(code);
        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.MARGIN, 8);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        try {
            BitMatrix matrix = new MultiFormatWriter().encode(code, format, width, height, hints);
            Bitmap bitmap = Bitmap.createBitmap(matrix.getWidth(), matrix.getHeight(), Bitmap.Config.ARGB_8888);
            for (int row = 0; row < matrix.getHeight(); row++) {
                for (int col = 0; col < matrix.getWidth(); col++) {
                    bitmap.setPixel(col, row, matrix.get(col, row) ? Color.BLACK : Color.WHITE);
                }
            }
            return bitmap;
        } catch (WriterException | IllegalArgumentException error) {
            return null;
        }
    }

    private BarcodeFormat barcodeFormat(String code) {
        if (code.matches("\\d{13}") && validCheckDigit(code)) return BarcodeFormat.EAN_13;
        if (code.matches("\\d{8}") && validCheckDigit(code)) return BarcodeFormat.EAN_8;
        if (code.matches("\\d{12}") && validCheckDigit(code)) return BarcodeFormat.UPC_A;
        return BarcodeFormat.CODE_128;
    }

    private boolean validCheckDigit(String code) {
        int sum = 0;
        int positionFromRight = 0;
        for (int index = code.length() - 2; index >= 0; index--) {
            int digit = code.charAt(index) - '0';
            sum += digit * (positionFromRight % 2 == 0 ? 3 : 1);
            positionFromRight++;
        }
        int expected = (10 - sum % 10) % 10;
        return expected == code.charAt(code.length() - 1) - '0';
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
