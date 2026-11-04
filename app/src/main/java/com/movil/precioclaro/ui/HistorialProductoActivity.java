package com.movil.precioclaro.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.movil.precioclaro.data.entity.HistorialPrecio;
import com.movil.precioclaro.databinding.ActivityHistorialBinding;
import com.movil.precioclaro.databinding.ItemHistorialBinding;
import com.movil.precioclaro.viewmodel.ProductoViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HistorialProductoActivity extends AppCompatActivity {

    private ActivityHistorialBinding binding;
    private HistorialAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityHistorialBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        String nombre = getIntent().getStringExtra("producto_nombre");
        int productoId = getIntent().getIntExtra("producto_id", 1);

        binding.tvProductoNombreHistorial.setText(nombre != null ? nombre : "Producto");

        binding.rvHistorial.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistorialAdapter();
        binding.rvHistorial.setAdapter(adapter);

        ProductoViewModel viewModel = new ViewModelProvider(this).get(ProductoViewModel.class);
        viewModel.getHistorialByProducto(productoId).observe(this, historial -> adapter.setHistorialList(historial));
    }

    static class HistorialAdapter extends RecyclerView.Adapter<HistorialAdapter.HistorialViewHolder> {
        private List<HistorialPrecio> historialList = new ArrayList<>();

        public void setHistorialList(List<HistorialPrecio> historialList) {
            this.historialList = historialList;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public HistorialViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemHistorialBinding binding = ItemHistorialBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false);
            return new HistorialViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull HistorialViewHolder holder, int position) {
            HistorialPrecio item = historialList.get(position);
            holder.bind(item);
        }

        @Override
        public int getItemCount() {
            return historialList.size();
        }

        static class HistorialViewHolder extends RecyclerView.ViewHolder {
            private final ItemHistorialBinding itemBinding;

            public HistorialViewHolder(@NonNull ItemHistorialBinding itemBinding) {
                super(itemBinding.getRoot());
                this.itemBinding = itemBinding;
            }

            public void bind(HistorialPrecio item) {
                itemBinding.tvFechaCambio.setText("Fecha: " + item.getFechaCambio());
                itemBinding.tvCostoHistorial.setText(String.format(Locale.getDefault(), "Costo Compra: Bs. %.2f", item.getCostoPromedio()));
                itemBinding.tvPrecioHistorial.setText(String.format(Locale.getDefault(), "Precio Venta: Bs. %.2f", item.getPrecioVenta()));
                itemBinding.tvMargenHistorial.setText(String.format(Locale.getDefault(), "Ganancia: Bs. %.2f", item.getMargenReal()));
            }
        }
    }
}
