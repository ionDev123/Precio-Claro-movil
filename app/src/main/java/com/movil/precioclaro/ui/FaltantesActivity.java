package com.movil.precioclaro.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.movil.precioclaro.data.entity.Faltante;
import com.movil.precioclaro.databinding.ActivityFaltantesBinding;
import com.movil.precioclaro.databinding.ItemFaltanteBinding;
import com.movil.precioclaro.viewmodel.ProductoViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FaltantesActivity extends AppCompatActivity {

    private ActivityFaltantesBinding binding;
    private ProductoViewModel viewModel;
    private FaltanteAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityFaltantesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.rvFaltantes.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FaltanteAdapter();
        binding.rvFaltantes.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(ProductoViewModel.class);
        viewModel.getAllFaltantes().observe(this, faltantes -> adapter.setFaltantes(faltantes));

        binding.btnNuevoFaltante.setOnClickListener(v -> mostrarDialogoNuevoFaltante());
    }

    private void mostrarDialogoNuevoFaltante() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Anotar Producto Faltante");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final EditText etNombre = new EditText(this);
        etNombre.setHint("Nombre del Producto (ej. Bicarbonato)");
        layout.addView(etNombre);

        final EditText etCantidad = new EditText(this);
        etCantidad.setHint("Cantidad sugerida a pedir");
        etCantidad.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etCantidad);

        builder.setView(layout);

        builder.setPositiveButton("Guardar Faltante", (dialog, which) -> {
            String nombre = etNombre.getText().toString().trim();
            String cantStr = etCantidad.getText().toString().trim();

            if (nombre.isEmpty()) {
                Toast.makeText(this, "El nombre del producto es obligatorio", Toast.LENGTH_SHORT).show();
                return;
            }

            int cantidad = cantStr.isEmpty() ? 1 : Integer.parseInt(cantStr);
            String fechaHoy = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

            Faltante faltante = new Faltante(nombre, cantidad, fechaHoy, false);
            viewModel.insertFaltante(faltante);

            Toast.makeText(this, "Faltante anotado para el preventista", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    class FaltanteAdapter extends RecyclerView.Adapter<FaltanteAdapter.FaltanteViewHolder> {
        private List<Faltante> faltantes = new ArrayList<>();

        public void setFaltantes(List<Faltante> faltantes) {
            this.faltantes = faltantes;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public FaltanteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemFaltanteBinding binding = ItemFaltanteBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false);
            return new FaltanteViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull FaltanteViewHolder holder, int position) {
            Faltante faltante = faltantes.get(position);
            holder.bind(faltante);
        }

        @Override
        public int getItemCount() {
            return faltantes.size();
        }

        class FaltanteViewHolder extends RecyclerView.ViewHolder {
            private final ItemFaltanteBinding itemBinding;

            public FaltanteViewHolder(@NonNull ItemFaltanteBinding itemBinding) {
                super(itemBinding.getRoot());
                this.itemBinding = itemBinding;
            }

            public void bind(Faltante faltante) {
                itemBinding.tvNombreFaltante.setText(faltante.getNombreProducto());
                itemBinding.tvCantidadPedida.setText("Pedir: " + faltante.getCantidadPedida() + " unidades");
                itemBinding.tvFechaFaltante.setText("Anotado: " + faltante.getFecha());

                if (faltante.isResuelto()) {
                    itemBinding.tvCantidadPedida.setTextColor(Color.parseColor("#34D399"));
                    itemBinding.btnMarcarComprado.setText("LLEGÓ / RESUELTO");
                    itemBinding.btnMarcarComprado.setEnabled(false);
                } else {
                    itemBinding.tvCantidadPedida.setTextColor(Color.parseColor("#A5B4FC"));
                    itemBinding.btnMarcarComprado.setText("Marcar como Pedido");
                    itemBinding.btnMarcarComprado.setEnabled(true);
                    itemBinding.btnMarcarComprado.setOnClickListener(v -> {
                        faltante.setResuelto(true);
                        viewModel.updateFaltante(faltante);
                        Toast.makeText(FaltantesActivity.this, "Faltante resuelto", Toast.LENGTH_SHORT).show();
                    });
                }
            }
        }
    }
}
