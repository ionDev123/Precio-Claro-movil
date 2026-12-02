package com.movil.precioclaro.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.movil.precioclaro.R;
import com.movil.precioclaro.auth.SessionStore;
import com.movil.precioclaro.data.entity.ProductEntity;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

public class ReportsActivity extends AppCompatActivity {
    private PriceClaroRepository repository;
    private SessionStore session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        session = new SessionStore(this);
        repository = new PriceClaroRepository(getApplication());

        findViewById(R.id.back).setOnClickListener(v -> finish());

        String role = session.role();
        if ("staff".equals(role)) {
            findViewById(R.id.restricted_notice).setVisibility(View.VISIBLE);
            findViewById(R.id.metrics_container).setVisibility(View.GONE);
        } else {
            observeMetrics();
        }
    }

    private void observeMetrics() {
        TextView totalValText = findViewById(R.id.metric_total_value);
        TextView lowStockText = findViewById(R.id.metric_low_stock);
        TextView activeCountText = findViewById(R.id.metric_active_count);
        LinearLayout list = findViewById(R.id.reports_list);

        repository.allProducts().observe(this, products -> {
            if (products == null) return;

            double totalValue = 0;
            int lowStockCount = 0;
            int activeCount = 0;

            for (ProductEntity p : products) {
                if (!p.archived) {
                    activeCount++;
                    totalValue += (p.stock * p.price);
                    if (p.stock <= p.minimumStock) {
                        lowStockCount++;
                    }
                }
            }

            totalValText.setText("Bs. " + String.format(java.util.Locale.getDefault(), "%.2f", totalValue));
            lowStockText.setText(lowStockCount + " productos");
            activeCountText.setText(activeCount + " activos");

            if (list != null) {
                list.removeAllViews();

                for (ProductEntity p : products) {
                    if (!p.archived && p.stock <= p.minimumStock) {
                        LinearLayout card = new LinearLayout(this);
                        card.setOrientation(LinearLayout.VERTICAL);
                        card.setBackgroundResource(R.drawable.bg_card);
                        card.setPadding(32, 24, 32, 24);
                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
                        params.setMargins(0, 0, 0, 16);
                        card.setLayoutParams(params);

                        TextView title = new TextView(this);
                        title.setText(p.name + "  •  Stock Actual: " + p.stock + " (Mín: " + p.minimumStock + ")");
                        title.setTextSize(15);
                        title.setTypeface(null, android.graphics.Typeface.BOLD);
                        title.setTextColor(getResources().getColor(R.color.red, getTheme()));
                        card.addView(title);

                        TextView sub = new TextView(this);
                        sub.setText("Categoría: " + (p.category != null ? p.category : "Sin categoría") + "  •  Precio: Bs. " + String.format(java.util.Locale.getDefault(), "%.2f", p.price));
                        sub.setTextColor(getResources().getColor(R.color.muted, getTheme()));
                        card.addView(sub);

                        list.addView(card);
                    }
                }

                if (lowStockCount == 0) {
                    TextView empty = new TextView(this);
                    empty.setText("No hay productos con alerta de stock bajo actualmente.");
                    empty.setTextColor(getResources().getColor(R.color.muted, getTheme()));
                    empty.setPadding(0, 16, 0, 16);
                    list.addView(empty);
                }
            }
        });
    }
}
