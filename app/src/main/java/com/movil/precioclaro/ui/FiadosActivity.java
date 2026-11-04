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

import com.movil.precioclaro.data.entity.Fiado;
import com.movil.precioclaro.databinding.ActivityFiadosBinding;
import com.movil.precioclaro.databinding.ItemFiadoBinding;
import com.movil.precioclaro.viewmodel.ProductoViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FiadosActivity extends AppCompatActivity {

    private ActivityFiadosBinding binding;
    private ProductoViewModel viewModel;
    private FiadoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityFiadosBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.rvFiados.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FiadoAdapter();
        binding.rvFiados.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(ProductoViewModel.class);

        viewModel.getAllFiados().observe(this, fiados -> {
            adapter.setFiados(fiados);
            double totalDeuda = 0;
            if (fiados != null) {
                for (Fiado f : fiados) {
                    if (!f.isPagado()) {
                        totalDeuda += f.getMontoDeuda();
                    }
                }
            }
            binding.tvTotalFiados.setText(String.format(Locale.getDefault(), "Bs. %.2f", totalDeuda));
        });

        binding.btnNuevoFiado.setOnClickListener(v -> mostrarDialogoNuevoFiado());
    }

    private void mostrarDialogoNuevoFiado() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Anotar Deuda de Cliente");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final EditText etNombre = new EditText(this);
        etNombre.setHint("Nombre del Cliente (ej. Don Pedro)");
        layout.addView(etNombre);

        final EditText etConcepto = new EditText(this);
        etConcepto.setHint("Concepto (ej. 2 leches y 1 arroz)");
        layout.addView(etConcepto);

        final EditText etMonto = new EditText(this);
        etMonto.setHint("Monto Deuda (Bs.)");
        etMonto.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etMonto);

        builder.setView(layout);

        builder.setPositiveButton("Guardar Deuda", (dialog, which) -> {
            String nombre = etNombre.getText().toString().trim();
            String concepto = etConcepto.getText().toString().trim();
            String montoStr = etMonto.getText().toString().trim();

            if (nombre.isEmpty() || montoStr.isEmpty()) {
                Toast.makeText(this, "Nombre y monto son obligatorios", Toast.LENGTH_SHORT).show();
                return;
            }

            double monto = Double.parseDouble(montoStr);
            String fechaHoy = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

            Fiado fiado = new Fiado(nombre, "", concepto.isEmpty() ? "Fiado vario" : concepto, monto, fechaHoy, false);
            viewModel.insertFiado(fiado);

            Toast.makeText(this, "Deuda anotada en el cuaderno", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    class FiadoAdapter extends RecyclerView.Adapter<FiadoAdapter.FiadoViewHolder> {
        private List<Fiado> fiados = new ArrayList<>();

        public void setFiados(List<Fiado> fiados) {
            this.fiados = fiados;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public FiadoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemFiadoBinding binding = ItemFiadoBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false);
            return new FiadoViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull FiadoViewHolder holder, int position) {
            Fiado fiado = fiados.get(position);
            holder.bind(fiado);
        }

        @Override
        public int getItemCount() {
            return fiados.size();
        }

        class FiadoViewHolder extends RecyclerView.ViewHolder {
            private final ItemFiadoBinding itemBinding;

            public FiadoViewHolder(@NonNull ItemFiadoBinding itemBinding) {
                super(itemBinding.getRoot());
                this.itemBinding = itemBinding;
            }

            public void bind(Fiado fiado) {
                itemBinding.tvClienteNombre.setText(fiado.getClienteNombre());
                itemBinding.tvMontoDeuda.setText(String.format(Locale.getDefault(), "Bs. %.2f", fiado.getMontoDeuda()));
                itemBinding.tvConcepto.setText("Concepto: " + fiado.getConcepto());
                itemBinding.tvFecha.setText("Fecha: " + fiado.getFecha());

                if (fiado.isPagado()) {
                    itemBinding.tvMontoDeuda.setTextColor(Color.parseColor("#34D399"));
                    itemBinding.btnCobrar.setText("PAGADO");
                    itemBinding.btnCobrar.setEnabled(false);
                } else {
                    itemBinding.tvMontoDeuda.setTextColor(Color.parseColor("#F87171"));
                    itemBinding.btnCobrar.setText("Cobrar Deuda");
                    itemBinding.btnCobrar.setEnabled(true);
                    itemBinding.btnCobrar.setOnClickListener(v -> {
                        fiado.setPagado(true);
                        viewModel.updateFiado(fiado);
                        Toast.makeText(FiadosActivity.this, "Deuda cobrada exitosamente", Toast.LENGTH_SHORT).show();
                    });
                }
            }
        }
    }
}
