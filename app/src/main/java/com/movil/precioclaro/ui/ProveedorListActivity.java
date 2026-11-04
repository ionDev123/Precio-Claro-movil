package com.movil.precioclaro.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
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

import com.movil.precioclaro.R;
import com.movil.precioclaro.data.entity.Proveedor;
import com.movil.precioclaro.databinding.ActivityProveedorListBinding;
import com.movil.precioclaro.viewmodel.ProductoViewModel;

import java.util.ArrayList;
import java.util.List;

public class ProveedorListActivity extends AppCompatActivity {

    private ActivityProveedorListBinding binding;
    private ProveedorAdapter adapter;
    private ProductoViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityProveedorListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.rvProveedores.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProveedorAdapter();
        binding.rvProveedores.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(ProductoViewModel.class);
        viewModel.getAllProveedores().observe(this, proveedores -> adapter.setProveedores(proveedores));

        binding.btnNuevoProveedor.setOnClickListener(v -> {
            startActivity(new Intent(this, RegistroProveedorActivity.class));
        });
    }

    private void mostrarOpcionesProveedor(Proveedor proveedor) {
        if (proveedor == null) return;
        CharSequence[] opciones = {"Editar Proveedor", "Eliminar Proveedor"};
        new AlertDialog.Builder(this)
                .setTitle(proveedor.getNombre())
                .setItems(opciones, (dialog, which) -> {
                    if (which == 0) {
                        editarProveedorDialog(proveedor);
                    } else {
                        viewModel.deleteProveedor(proveedor);
                        Toast.makeText(this, "Proveedor eliminado", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void editarProveedorDialog(Proveedor proveedor) {
        if (proveedor == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Editar Proveedor / Preventista");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final EditText etNombre = new EditText(this);
        etNombre.setHint("Nombre del Proveedor / Empresa");
        etNombre.setText(proveedor.getNombre());
        layout.addView(etNombre);

        final EditText etTelefono = new EditText(this);
        etTelefono.setHint("Teléfono / WhatsApp");
        etTelefono.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        etTelefono.setText(proveedor.getTelefono());
        layout.addView(etTelefono);

        builder.setView(layout);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String nuevoNombre = etNombre.getText().toString().trim();
            String nuevoTel = etTelefono.getText().toString().trim();

            if (nuevoNombre.isEmpty()) {
                Toast.makeText(this, "El nombre del proveedor es obligatorio", Toast.LENGTH_SHORT).show();
                return;
            }

            proveedor.setNombre(nuevoNombre);
            proveedor.setTelefono(nuevoTel);
            viewModel.updateProveedor(proveedor);
            Toast.makeText(this, "Proveedor actualizado", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    class ProveedorAdapter extends RecyclerView.Adapter<ProveedorAdapter.ProveedorViewHolder> {
        private List<Proveedor> proveedores = new ArrayList<>();

        public void setProveedores(List<Proveedor> proveedores) {
            this.proveedores = proveedores;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ProveedorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
            return new ProveedorViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ProveedorViewHolder holder, int position) {
            Proveedor prov = proveedores.get(position);
            holder.text1.setText(prov.getNombre());
            holder.text1.setTextColor(holder.itemView.getResources().getColor(R.color.texto_principal, null));
            holder.text2.setText("WhatsApp / Tel: " + (prov.getTelefono().isEmpty() ? "Sin número" : prov.getTelefono()));
            holder.text2.setTextColor(holder.itemView.getResources().getColor(R.color.texto_secundario, null));

            holder.itemView.setOnClickListener(v -> mostrarOpcionesProveedor(prov));
        }

        @Override
        public int getItemCount() {
            return proveedores.size();
        }

        class ProveedorViewHolder extends RecyclerView.ViewHolder {
            TextView text1, text2;

            public ProveedorViewHolder(@NonNull View itemView) {
                super(itemView);
                text1 = itemView.findViewById(android.R.id.text1);
                text2 = itemView.findViewById(android.R.id.text2);
            }
        }
    }
}
