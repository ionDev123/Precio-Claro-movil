package com.movil.precioclaro;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.movil.precioclaro.data.api.ApiClient;
import com.movil.precioclaro.data.api.DataDtos;
import com.movil.precioclaro.data.auth.SessionStore;
import com.movil.precioclaro.data.entity.Producto;
import com.movil.precioclaro.databinding.ActivityMainBinding;
import com.movil.precioclaro.ui.AsistenteVozActivity;
import com.movil.precioclaro.ui.CategoriaListActivity;
import com.movil.precioclaro.ui.ConfiguracionActivity;
import com.movil.precioclaro.ui.EscanerActivity;
import com.movil.precioclaro.ui.FaltantesActivity;
import com.movil.precioclaro.ui.FiadosActivity;
import com.movil.precioclaro.ui.LoginActivity;
import com.movil.precioclaro.ui.OfertasActivity;
import com.movil.precioclaro.ui.adapter.ProductoAdapter;
import com.movil.precioclaro.ui.ProveedorListActivity;
import com.movil.precioclaro.ui.RegistroCompraActivity;
import com.movil.precioclaro.ui.RegistroProductoActivity;
import com.movil.precioclaro.ui.RespaldoActivity;
import com.movil.precioclaro.viewmodel.ProductoViewModel;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private ProductoViewModel viewModel;
    private ProductoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Verificar Bloqueo Biométrico Opcional
        SharedPreferences prefs = getSharedPreferences("precio_claro_config", MODE_PRIVATE);
        boolean biometricEnabled = prefs.getBoolean("biometric_enabled", false);
        boolean authenticated = getIntent().getBooleanExtra("authenticated", false);
        SessionStore sessionStore = new SessionStore(this);

        if (!sessionStore.isAuthenticated()) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        if (biometricEnabled && !authenticated) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setHasFixedSize(true);

        adapter = new ProductoAdapter();
        binding.recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(ProductoViewModel.class);

        viewModel.getAllProductos().observe(this, this::actualizarListaYDashboard);
        sincronizarProductosIniciales();

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    viewModel.getAllProductos().observe(MainActivity.this, MainActivity.this::actualizarListaYDashboard);
                } else {
                    viewModel.searchProductos(query).observe(MainActivity.this, MainActivity.this::actualizarListaYDashboard);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.btnEscanearInicio.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, EscanerActivity.class)));
        binding.btnAsistenteVoz.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AsistenteVozActivity.class)));

        binding.btnMenuOpciones.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(MainActivity.this, binding.btnMenuOpciones);
            popup.getMenuInflater().inflate(R.menu.main_menu, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.action_categorias) {
                    startActivity(new Intent(MainActivity.this, CategoriaListActivity.class));
                    return true;
                } else if (itemId == R.id.action_faltantes) {
                    startActivity(new Intent(MainActivity.this, FaltantesActivity.class));
                    return true;
                } else if (itemId == R.id.action_proveedores) {
                    startActivity(new Intent(MainActivity.this, ProveedorListActivity.class));
                    return true;
                } else if (itemId == R.id.action_respaldo) {
                    startActivity(new Intent(MainActivity.this, RespaldoActivity.class));
                    return true;
                } else if (itemId == R.id.action_configuracion) {
                    startActivity(new Intent(MainActivity.this, ConfiguracionActivity.class));
                    return true;
                }
                return false;
            });
            popup.show();
        });

        binding.fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RegistroProductoActivity.class);
            startActivity(intent);
        });

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_escaner) {
                startActivity(new Intent(MainActivity.this, EscanerActivity.class));
                return true;
            } else if (itemId == R.id.nav_fiados) {
                startActivity(new Intent(MainActivity.this, FiadosActivity.class));
                return true;
            } else if (itemId == R.id.nav_compras) {
                startActivity(new Intent(MainActivity.this, RegistroCompraActivity.class));
                return true;
            } else if (itemId == R.id.nav_ofertas) {
                startActivity(new Intent(MainActivity.this, OfertasActivity.class));
                return true;
            }
            return true;
        });
    }

    private void actualizarListaYDashboard(List<Producto> productos) {
        adapter.setProductos(productos);

        double valorTotal = 0;
        int alertasRojas = 0;
        int alertasAmarillas = 0;

        if (productos != null) {
            for (Producto p : productos) {
                valorTotal += p.getPrecioActual();
                if (p.getEstadoAlerta() == 2) alertasRojas++;
                else if (p.getEstadoAlerta() == 1) alertasAmarillas++;
            }
            binding.tvValorTotal.setText(String.format(Locale.getDefault(), "Bs. %.2f", valorTotal));
            binding.tvTotalProductos.setText(String.format(Locale.getDefault(), "%d ítems", productos.size()));
            binding.tvAlertasRojas.setText(String.format(Locale.getDefault(), "%d Vencidos", alertasRojas));
            binding.tvAlertasAmarillas.setText(String.format(Locale.getDefault(), "%d Próximos", alertasAmarillas));
        }
    }

    private void sincronizarProductosIniciales() {
        ApiClient.getInstance(this).data().readSnapshot().enqueue(new Callback<DataDtos.SnapshotResponse>() {
            @Override
            public void onResponse(Call<DataDtos.SnapshotResponse> call, Response<DataDtos.SnapshotResponse> response) {
                if (response.code() == 401) {
                    new SessionStore(MainActivity.this).clear();
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                    finish();
                    return;
                }
                if (!response.isSuccessful() || response.body() == null || response.body().data == null) return;
                for (DataDtos.ProductoDto remoto : response.body().data.productos) {
                    int estadoAlerta = "rojo".equalsIgnoreCase(remoto.estado) ? 2
                            : "amarillo".equalsIgnoreCase(remoto.estado) ? 1 : 0;
                    Producto local = new Producto(
                            remoto.nombre,
                            1,
                            remoto.codigoBarras != null ? remoto.codigoBarras : "",
                            remoto.margen <= 100 ? (int) Math.round(remoto.margen) : 30,
                            remoto.precio,
                            remoto.costoPromedio,
                            "Sin vencimiento",
                            estadoAlerta,
                            remoto.imagen != null ? remoto.imagen : "",
                            false
                    );
                    local.setRemoteId(remoto.id);
                    local.setStock(remoto.stock);
                    local.setStockMinimo(remoto.stockMinimo);
                    local.setPrecioPromocional(remoto.precioPromocional);
                    local.setFechaInicioPromocion(remoto.fechaInicioPromocion);
                    local.setFechaFinPromocion(remoto.fechaFinPromocion);
                    viewModel.upsertRemote(local, remoto.id);
                }
            }

            @Override
            public void onFailure(Call<DataDtos.SnapshotResponse> call, Throwable t) {
                // Mantiene Room y no elimina ni reemplaza datos locales ante pérdida de red.
            }
        });
    }
}
