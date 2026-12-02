package com.movil.precioclaro.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.movil.precioclaro.R;
import com.movil.precioclaro.api.ApiDtos;
import com.movil.precioclaro.data.dao.AppDao;
import com.movil.precioclaro.data.db.AppDatabase;
import com.movil.precioclaro.data.entity.ProductEntity;
import com.movil.precioclaro.data.entity.SupplierEntity;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PurchaseFormActivity extends AppCompatActivity {
    private AppDao dao;
    private PriceClaroRepository repository;
    private ProductEntity product = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_purchase);

        dao = AppDatabase.get(getApplication()).dao();
        repository = new PriceClaroRepository(getApplication());

        findViewById(R.id.back).setOnClickListener(v -> finish());

        loadSuppliersSpinner();
        loadProductData();
        setupFormCalculations();
        setupFocusAutoScroll();
    }

    private void setupFocusAutoScroll() {
        android.widget.ScrollView scrollView = findViewById(R.id.purchase_scroll_view);
        if (scrollView == null) return;

        View.OnFocusChangeListener focusListener = (v, hasFocus) -> {
            if (hasFocus) {
                scrollView.postDelayed(() -> {
                    int[] location = new int[2];
                    v.getLocationOnScreen(location);
                    scrollView.smoothScrollBy(0, location[1] - 250);
                }, 200);
            }
        };

        int[] ids = new int[]{R.id.product_id, R.id.lot, R.id.date, R.id.quantity, R.id.cost, R.id.new_price, R.id.invoice};
        for (int id : ids) {
            View view = findViewById(id);
            if (view != null) {
                view.setOnFocusChangeListener(focusListener);
            }
        }
    }

    private void loadSuppliersSpinner() {
        Spinner suppSpinner = findViewById(R.id.supplier_spinner);
        dao.suppliers().observe(this, suppliers -> {
            List<String> names = new ArrayList<>();
            if (suppliers != null && !suppliers.isEmpty()) {
                for (SupplierEntity s : suppliers) {
                    if (s != null && s.name != null && !s.name.trim().isEmpty()) {
                        names.add(s.name.trim());
                    }
                }
            }
            if (names.isEmpty()) names.add("General");

            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            if (suppSpinner != null) suppSpinner.setAdapter(adapter);
        });
    }

    private void loadProductData() {
        int passedRemoteId = getIntent().getIntExtra("remote_id", 0);
        int passedLocalId = getIntent().getIntExtra("product_id", 0);
        EditText productIdInput = findViewById(R.id.product_id);
        EditText newPriceInput = findViewById(R.id.new_price);

        if (passedRemoteId > 0) {
            productIdInput.setText(String.valueOf(passedRemoteId));
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            if (passedRemoteId > 0) {
                product = dao.productByRemoteId(passedRemoteId);
            }
            if (product == null && passedLocalId > 0) {
                for (ProductEntity p : dao.products().getValue() != null ? dao.products().getValue() : java.util.Collections.<ProductEntity>emptyList()) {
                    if (p.id == passedLocalId) { product = p; break; }
                }
            }

            runOnUiThread(() -> {
                TextView productNameText = findViewById(R.id.selected_product_name);
                TextView productInfoText = findViewById(R.id.selected_product_info);

                if (product != null) {
                    productNameText.setText(product.name != null ? product.name : "Producto #" + product.id);
                    productInfoText.setText("ID Remoto: " + (product.remoteId != null ? product.remoteId : "Local") + "  •  Stock Actual: " + product.stock + " (Mín: " + product.minimumStock + ")");
                    if (product.remoteId != null) {
                        productIdInput.setText(String.valueOf(product.remoteId));
                    }
                    if (newPriceInput != null && product.price > 0) {
                        newPriceInput.setText(String.format(Locale.US, "%.2f", product.price));
                    }
                }
            });
        });
    }

    private void setupFormCalculations() {
        EditText quantity = findViewById(R.id.quantity);
        EditText cost = findViewById(R.id.cost);
        EditText newPriceInput = findViewById(R.id.new_price);
        EditText lot = findViewById(R.id.lot);
        EditText date = findViewById(R.id.date);
        EditText invoice = findViewById(R.id.invoice);
        EditText productIdInput = findViewById(R.id.product_id);
        Spinner suppSpinner = findViewById(R.id.supplier_spinner);

        TextView costSummaryText = findViewById(R.id.total_cost_summary);
        TextView unitProfitSummaryText = findViewById(R.id.unit_profit_summary);
        TextView totalProfitSummaryText = findViewById(R.id.total_profit_summary);

        lot.setText("LOTE-" + new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date()));
        date.setText(new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()));

        TextWatcher calcWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                try {
                    int qty = Integer.parseInt(quantity.getText().toString().trim());
                    double unitCost = Double.parseDouble(cost.getText().toString().trim());
                    double newPrice = Double.parseDouble(newPriceInput.getText().toString().trim());

                    double totalCost = qty * unitCost;
                    double unitProfit = newPrice - unitCost;
                    double totalProfit = qty * unitProfit;

                    if (costSummaryText != null) costSummaryText.setText("Costo Total de Compra: Bs. " + String.format(Locale.getDefault(), "%.2f", totalCost));
                    if (unitProfitSummaryText != null) unitProfitSummaryText.setText("Ganancia Directa por Unidad: Bs. " + String.format(Locale.getDefault(), "%.2f", unitProfit));
                    if (totalProfitSummaryText != null) totalProfitSummaryText.setText("Ganancia Estimada del Lote: Bs. " + String.format(Locale.getDefault(), "%.2f", totalProfit));
                } catch (Exception ignored) {
                    if (costSummaryText != null) costSummaryText.setText("Costo Total de Compra: Bs. 0.00");
                    if (unitProfitSummaryText != null) unitProfitSummaryText.setText("Ganancia Directa por Unidad: Bs. 0.00");
                    if (totalProfitSummaryText != null) totalProfitSummaryText.setText("Ganancia Estimada del Lote: Bs. 0.00");
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        };

        quantity.addTextChangedListener(calcWatcher);
        cost.addTextChangedListener(calcWatcher);
        newPriceInput.addTextChangedListener(calcWatcher);

        findViewById(R.id.save).setOnClickListener(v -> {
            try {
                int remoteId = Integer.parseInt(productIdInput.getText().toString().trim());
                int cantidad = Integer.parseInt(quantity.getText().toString().trim());
                double costoVal = Double.parseDouble(cost.getText().toString().trim());
                double nuevoPrecioVal = Double.parseDouble(newPriceInput.getText().toString().trim());
                String lotVal = lot.getText().toString().trim();
                String dateVal = date.getText().toString().trim();
                String invoiceVal = invoice.getText().toString().trim();

                String supplierVal = "General";
                if (suppSpinner != null && suppSpinner.getSelectedItem() != null) {
                    supplierVal = suppSpinner.getSelectedItem().toString();
                }

                if (cantidad < 1 || costoVal <= 0 || nuevoPrecioVal <= 0) {
                    Toast.makeText(this, "Ingresa una cantidad, costo y nuevo precio válidos mayores a cero", Toast.LENGTH_SHORT).show();
                    return;
                }

                Button save = (Button) v;
                save.setEnabled(false);

                final String finalSupplier = supplierVal;
                final double calcMargin = costoVal > 0 ? ((nuevoPrecioVal - costoVal) / costoVal) * 100.0 : 0.0;

                repository.createPurchase(
                        remoteId,
                        lotVal,
                        dateVal,
                        null,
                        cantidad,
                        costoVal,
                        invoiceVal,
                        finalSupplier,
                        nuevoPrecioVal,
                        new Callback<Object>() {
                            @Override
                            public void onResponse(Call<Object> call, Response<Object> response) {
                                save.setEnabled(true);
                                if (!response.isSuccessful()) {
                                    Toast.makeText(PurchaseFormActivity.this, "Compra rechazada por el servidor (" + response.code() + ")", Toast.LENGTH_LONG).show();
                                    return;
                                }
                                Toast.makeText(PurchaseFormActivity.this, "Compra y precio de venta actualizados", Toast.LENGTH_SHORT).show();

                                // 1. Direct product price update on server
                                if (remoteId > 0) {
                                    java.util.Map<String, Object> updateProductReq = new java.util.HashMap<>();
                                    updateProductReq.put("precio", nuevoPrecioVal);
                                    updateProductReq.put("costoPromedio", costoVal);
                                    updateProductReq.put("proveedor", finalSupplier);
                                    updateProductReq.put("margen", calcMargin);
                                    repository.updateProduct(remoteId, updateProductReq, new Callback<ApiDtos.ProductDto>() {
                                        @Override public void onResponse(Call<ApiDtos.ProductDto> c, Response<ApiDtos.ProductDto> r) {}
                                        @Override public void onFailure(Call<ApiDtos.ProductDto> c, Throwable t) {}
                                    });
                                }

                                // 2. Direct product price update in Room DB
                                Executors.newSingleThreadExecutor().execute(() -> {
                                    ProductEntity p = null;
                                    if (remoteId > 0) p = dao.productByRemoteId(remoteId);
                                    if (p == null && product != null && product.remoteId != null) {
                                        p = dao.productByRemoteId(product.remoteId);
                                    }
                                    if (p != null) {
                                        p.stock += cantidad;
                                        p.averageCost = costoVal;
                                        p.price = nuevoPrecioVal;
                                        p.margin = calcMargin;
                                        p.supplier = finalSupplier;
                                        dao.upsertProduct(p);
                                    }
                                });

                                finish();
                            }

                            @Override
                            public void onFailure(Call<Object> call, Throwable error) {
                                save.setEnabled(true);
                                Toast.makeText(PurchaseFormActivity.this, "Sin conexión. La compra no fue registrada", Toast.LENGTH_LONG).show();
                            }
                        });
            } catch (Exception error) {
                Toast.makeText(this, "Completa los campos obligatorios (*)", Toast.LENGTH_LONG).show();
            }
        });
    }
}
