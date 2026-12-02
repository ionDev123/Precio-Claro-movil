package com.movil.precioclaro.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.movil.precioclaro.R;
import com.movil.precioclaro.auth.SessionStore;
import com.movil.precioclaro.data.repository.PriceClaroRepository;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SessionStore session = new SessionStore(this);
        if (!session.isAuthenticated()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        TextView status = findViewById(R.id.sync_status);
        Button sync = findViewById(R.id.sync);
        PriceClaroRepository repository = new PriceClaroRepository(getApplication());

        View.OnClickListener synchronize = view -> repository.synchronize(new PriceClaroRepository.SyncCallback() {
            @Override
            public void onSuccess(int products, int suppliers, int categories) {
                status.setText("Sincronizado · " + products + " productos · " + suppliers + " proveedores · " + categories + " categorías");
            }

            @Override
            public void onHttpError(int statusCode) {
                if (statusCode == 401) {
                    session.clear();
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                    finish();
                    return;
                }
                status.setText("Error API " + statusCode + " · datos locales conservados");
            }

            @Override
            public void onFailure(String message) {
                status.setText("Sin conexión · datos locales conservados");
            }
        });
        sync.setOnClickListener(synchronize);
        synchronize.onClick(sync);

        findViewById(R.id.products).setOnClickListener(v -> startActivity(new Intent(this, ProductsActivity.class)));
        findViewById(R.id.catalog).setOnClickListener(v -> startActivity(new Intent(this, CatalogActivity.class)));
        findViewById(R.id.purchases).setOnClickListener(v -> startActivity(new Intent(this, PurchasesActivity.class)));
        findViewById(R.id.reports).setOnClickListener(v -> startActivity(new Intent(this, ReportsActivity.class)));
        findViewById(R.id.offers).setOnClickListener(v -> startActivity(new Intent(this, OffersActivity.class)));
        findViewById(R.id.labels).setOnClickListener(v -> startActivity(new Intent(this, LabelsActivity.class)));

        String role = session.role();
        View users = findViewById(R.id.users);
        View audit = findViewById(R.id.audit);
        View backup = findViewById(R.id.backup);
        users.setVisibility("owner".equals(role) ? View.VISIBLE : View.GONE);
        audit.setVisibility("owner".equals(role) || "manager".equals(role) ? View.VISIBLE : View.GONE);
        backup.setVisibility("owner".equals(role) ? View.VISIBLE : View.GONE);

        users.setOnClickListener(v -> startActivity(new Intent(this, UsersActivity.class)));
        audit.setOnClickListener(v -> startActivity(new Intent(this, AuditActivity.class)));
        backup.setOnClickListener(v -> startActivity(new Intent(this, BackupActivity.class)));

        findViewById(R.id.logout).setOnClickListener(v -> {
            session.clear();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
