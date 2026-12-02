package com.movil.precioclaro.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.movil.precioclaro.R;
import com.movil.precioclaro.auth.SessionStore;
import com.movil.precioclaro.data.entity.ProductEntity;
import com.movil.precioclaro.data.repository.PriceClaroRepository;
import com.movil.precioclaro.utils.ImageUtils;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private enum FilterMode { ALL, SUFFICIENT, LOW_STOCK, ARCHIVED }

    private PriceClaroRepository repository;
    private SessionStore session;
    private FilterMode currentFilter = FilterMode.ALL;
    private String currentSearchQuery = "";
    private List<ProductEntity> allProductsList = new ArrayList<>();
    private ActivityResultLauncher<Intent> barcodeLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        session = new SessionStore(this);
        if (!session.isAuthenticated()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        repository = new PriceClaroRepository(getApplication());

        setupBarcodeLauncher();
        setupHeader();
        setupSearchAndScan();
        setupFilters();
        setupBottomNavigation();
        observeProducts();
    }

    private void setupBarcodeLauncher() {
        barcodeLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String barcode = result.getData().getStringExtra("barcode_result");
                        if (barcode != null && !barcode.trim().isEmpty()) {
                            EditText searchInput = findViewById(R.id.search_input);
                            searchInput.setText(barcode.trim());
                            Toast.makeText(this, "Código escaneado: " + barcode, Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
    }

    private void setupHeader() {
        TextView roleBadge = findViewById(R.id.role_badge);
        String role = session.role();

        if (roleBadge != null) {
            if ("owner".equals(role)) roleBadge.setText("Propietario");
            else if ("manager".equals(role)) roleBadge.setText("Supervisor");
            else roleBadge.setText("Personal");
        }

        TextView syncStatus = findViewById(R.id.sync_status);
        Button syncBtn = findViewById(R.id.sync);

        syncBtn.setOnClickListener(v -> {
            syncBtn.setEnabled(false);
            syncStatus.setText("Sincronizando...");
            repository.synchronize(new PriceClaroRepository.SyncCallback() {
                @Override
                public void onSuccess(int products, int suppliers, int categories) {
                    syncBtn.setEnabled(true);
                    syncStatus.setText("Sincronizado: " + products + " productos");
                    Toast.makeText(MainActivity.this, "Sincronizados " + products + " productos", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onHttpError(int statusCode) {
                    syncBtn.setEnabled(true);
                    if (statusCode == 401) {
                        session.clear();
                        Toast.makeText(MainActivity.this, "Sesión expirada. Inicia sesión nuevamente.", Toast.LENGTH_LONG).show();
                        startActivity(new Intent(MainActivity.this, LoginActivity.class));
                        finish();
                        return;
                    }
                    syncStatus.setText("Error API " + statusCode + " - datos locales conservados");
                }

                @Override
                public void onFailure(String message) {
                    syncBtn.setEnabled(true);
                    syncStatus.setText("Sin conexión - datos locales conservados");
                }
            });
        });

        findViewById(R.id.logout).setOnClickListener(v -> performLogout());

        View btnCreate = findViewById(R.id.btn_create_product);
        if ("staff".equals(role)) {
            btnCreate.setVisibility(View.GONE);
        } else {
            btnCreate.setOnClickListener(v -> startActivity(new Intent(this, ProductEditorActivity.class)));
        }
    }

    private void performLogout() {
        com.movil.precioclaro.api.ApiClient.get(this).service().logout().enqueue(new Callback<Object>() {
            @Override
            public void onResponse(Call<Object> call, Response<Object> response) {
                session.clear();
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
                finish();
            }

            @Override
            public void onFailure(Call<Object> call, Throwable t) {
                session.clear();
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
                finish();
            }
        });
    }

    private void setupSearchAndScan() {
        EditText searchInput = findViewById(R.id.search_input);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString().trim().toLowerCase();
                renderProductList();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btn_scan).setOnClickListener(v ->
                barcodeLauncher.launch(new Intent(this, BarcodeScanActivity.class)));
    }

    private void setupFilters() {
        Button filterAll = findViewById(R.id.filter_all);
        Button filterSufficient = findViewById(R.id.filter_sufficient);
        Button filterLowStock = findViewById(R.id.filter_low_stock);
        Button filterArchived = findViewById(R.id.filter_archived);

        View.OnClickListener listener = v -> {
            int id = v.getId();
            if (id == R.id.filter_all) currentFilter = FilterMode.ALL;
            else if (id == R.id.filter_sufficient) currentFilter = FilterMode.SUFFICIENT;
            else if (id == R.id.filter_low_stock) currentFilter = FilterMode.LOW_STOCK;
            else if (id == R.id.filter_archived) currentFilter = FilterMode.ARCHIVED;

            updateFilterButtonStyles(filterAll, filterSufficient, filterLowStock, filterArchived);
            renderProductList();
        };

        filterAll.setOnClickListener(listener);
        filterSufficient.setOnClickListener(listener);
        filterLowStock.setOnClickListener(listener);
        filterArchived.setOnClickListener(listener);

        if ("staff".equals(session.role())) {
            filterArchived.setVisibility(View.GONE);
        }
    }

    private void updateFilterButtonStyles(Button all, Button suff, Button low, Button arch) {
        all.setBackgroundResource(currentFilter == FilterMode.ALL ? R.drawable.bg_button_primary : R.drawable.bg_button_secondary);
        all.setTextColor(getResources().getColor(currentFilter == FilterMode.ALL ? R.color.white : R.color.purple, getTheme()));

        suff.setBackgroundResource(currentFilter == FilterMode.SUFFICIENT ? R.drawable.bg_button_primary : R.drawable.bg_button_secondary);
        suff.setTextColor(getResources().getColor(currentFilter == FilterMode.SUFFICIENT ? R.color.white : R.color.purple, getTheme()));

        low.setBackgroundResource(currentFilter == FilterMode.LOW_STOCK ? R.drawable.bg_button_primary : R.drawable.bg_button_secondary);
        low.setTextColor(getResources().getColor(currentFilter == FilterMode.LOW_STOCK ? R.color.white : R.color.purple, getTheme()));

        arch.setBackgroundResource(currentFilter == FilterMode.ARCHIVED ? R.drawable.bg_button_primary : R.drawable.bg_button_secondary);
        arch.setTextColor(getResources().getColor(currentFilter == FilterMode.ARCHIVED ? R.color.white : R.color.purple, getTheme()));
    }

    private void observeProducts() {
        repository.allProducts().observe(this, products -> {
            if (products != null) {
                allProductsList = products;
                renderProductList();
            }
        });
    }

    private void renderProductList() {
        LinearLayout list = findViewById(R.id.products_list);
        if (list == null) return;
        list.removeAllViews();

        List<ProductEntity> filtered = new ArrayList<>();
        for (ProductEntity p : allProductsList) {
            // 1. Filter status
            if (currentFilter == FilterMode.SUFFICIENT && (p.archived || p.stock <= p.minimumStock)) continue;
            if (currentFilter == FilterMode.LOW_STOCK && (p.archived || p.stock > p.minimumStock)) continue;
            if (currentFilter == FilterMode.ARCHIVED && !p.archived) continue;
            if (currentFilter == FilterMode.ALL && p.archived) continue;

            // 2. Search query (Name or Barcode)
            if (!currentSearchQuery.isEmpty()) {
                String name = p.name != null ? p.name.toLowerCase() : "";
                String barcode = p.barcode != null ? p.barcode.toLowerCase() : "";
                if (!name.contains(currentSearchQuery) && !barcode.contains(currentSearchQuery)) {
                    continue;
                }
            }

            filtered.add(p);
        }

        if (filtered.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(allProductsList.isEmpty() ? "Sin productos en la base de datos. Presiona Sincronizar." : "No se encontraron productos con el filtro aplicado.");
            empty.setTextColor(getResources().getColor(R.color.muted, getTheme()));
            empty.setPadding(16, 32, 16, 32);
            empty.setGravity(Gravity.CENTER);
            list.addView(empty);
            return;
        }

        for (ProductEntity p : filtered) {
            View card = createProductCard(p);
            card.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, ProductDetailActivity.class);
                intent.putExtra("product_id", p.id);
                if (p.remoteId != null) intent.putExtra("remote_id", p.remoteId);
                startActivity(intent);
            });
            list.addView(card);
        }
    }

    private View createProductCard(ProductEntity p) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        card.setElevation(dpToPx(2));
        card.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dpToPx(10));
        card.setLayoutParams(params);

        // Product Thumbnail
        if (p.image != null && !p.image.trim().isEmpty()) {
            ImageView imgView = new ImageView(this);
            imgView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imgView.setBackgroundResource(R.drawable.bg_badge_purple);
            imgView.setClipToOutline(true);
            LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(dpToPx(60), dpToPx(60));
            imgParams.setMargins(0, 0, dpToPx(12), 0);
            card.addView(imgView, imgParams);
            ImageUtils.loadImage(imgView, p.image);
        }

        // Details Container
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        content.setLayoutParams(contentParams);

        // Top Row (Title + Status Badge)
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText((p.name != null && !p.name.trim().isEmpty()) ? p.name : "Producto #" + (p.remoteId != null ? p.remoteId : p.id));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setTextColor(getResources().getColor(R.color.text, getTheme()));

        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        topRow.addView(title, titleParams);

        TextView badge = new TextView(this);
        String badgeText = p.archived ? "Archivado" : (p.stock <= p.minimumStock ? "Stock Bajo" : "Activo");
        badge.setText(badgeText);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        badge.setTypeface(null, android.graphics.Typeface.BOLD);
        badge.setPadding(dpToPx(8), dpToPx(3), dpToPx(8), dpToPx(3));

        if (p.archived) {
            badge.setBackgroundResource(R.drawable.bg_badge_purple);
            badge.setTextColor(getResources().getColor(R.color.purple, getTheme()));
        } else if (p.stock <= p.minimumStock) {
            badge.setBackgroundResource(R.drawable.bg_badge_red);
            badge.setTextColor(getResources().getColor(R.color.red, getTheme()));
        } else {
            badge.setBackgroundResource(R.drawable.bg_badge_green);
            badge.setTextColor(getResources().getColor(R.color.green, getTheme()));
        }
        topRow.addView(badge);
        content.addView(topRow);

        // Subtitle Info
        TextView sub = new TextView(this);
        String subText = "Bs. " + String.format(java.util.Locale.getDefault(), "%.2f", p.price)
                + "  •  Stock: " + p.stock + " (Mín: " + p.minimumStock + ")"
                + (p.category != null ? "  •  " + p.category : "");
        sub.setText(subText);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        sub.setTextColor(getResources().getColor(R.color.muted, getTheme()));
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subParams.setMargins(0, dpToPx(4), 0, 0);
        content.addView(sub, subParams);

        card.addView(content);
        return card;
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        if (bottomNav == null) return;

        String role = session.role();
        if ("staff".equals(role)) {
            bottomNav.getMenu().findItem(R.id.nav_categories).setVisible(false);
            bottomNav.getMenu().findItem(R.id.nav_suppliers).setVisible(false);
            bottomNav.getMenu().findItem(R.id.nav_reports).setVisible(false);
        }

        // Unselect all items so no tab appears highlighted by default
        bottomNav.getMenu().setGroupCheckable(0, true, false);
        for (int i = 0; i < bottomNav.getMenu().size(); i++) {
            bottomNav.getMenu().getItem(i).setChecked(false);
        }
        bottomNav.getMenu().setGroupCheckable(0, true, true);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_categories) {
                startActivity(new Intent(this, CategoriesActivity.class));
                return false;
            } else if (itemId == R.id.nav_suppliers) {
                startActivity(new Intent(this, SuppliersActivity.class));
                return false;
            } else if (itemId == R.id.nav_reports) {
                startActivity(new Intent(this, ReportsActivity.class));
                return false;
            } else if (itemId == R.id.nav_guide) {
                startActivity(new Intent(this, UsageGuideActivity.class));
                return false;
            } else if (itemId == R.id.nav_more) {
                showAdministrationMenu();
                return false;
            }
            return false;
        });
    }

    private void showAdministrationMenu() {
        String role = session.role();
        List<String> options = new ArrayList<>();
        options.add("Ofertas");
        options.add("Etiquetas");
        options.add("Guía de Uso");

        if ("owner".equals(role) || "manager".equals(role)) {
            options.add("Bitácora de Auditoría");
        }
        if ("owner".equals(role)) {
            options.add("Administración de Usuarios");
            options.add("Respaldo de Datos");
        }

        CharSequence[] items = options.toArray(new CharSequence[0]);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Módulos de Administración");
        builder.setItems(items, (dialog, which) -> {
            String selected = options.get(which);
            if ("Ofertas".equals(selected)) startActivity(new Intent(this, OffersActivity.class));
            else if ("Etiquetas".equals(selected)) startActivity(new Intent(this, LabelsActivity.class));
            else if ("Guía de Uso".equals(selected)) startActivity(new Intent(this, UsageGuideActivity.class));
            else if ("Bitácora de Auditoría".equals(selected)) startActivity(new Intent(this, AuditActivity.class));
            else if ("Administración de Usuarios".equals(selected)) startActivity(new Intent(this, UsersActivity.class));
            else if ("Respaldo de Datos".equals(selected)) startActivity(new Intent(this, BackupActivity.class));
        });
        builder.show();
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }
}
