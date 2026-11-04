package com.movil.precioclaro.ui;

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
import com.movil.precioclaro.data.entity.Categoria;
import com.movil.precioclaro.databinding.ActivityCategoriaListBinding;
import com.movil.precioclaro.viewmodel.ProductoViewModel;

import java.util.ArrayList;
import java.util.List;

public class CategoriaListActivity extends AppCompatActivity {

    private ActivityCategoriaListBinding binding;
    private CategoriaAdapter adapter;
    private ProductoViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityCategoriaListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.rvCategorias.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CategoriaAdapter();
        binding.rvCategorias.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(ProductoViewModel.class);
        viewModel.getAllCategorias().observe(this, categorias -> adapter.setCategorias(categorias));

        binding.btnNuevaCategoria.setOnClickListener(v -> mostrarDialogoNuevaCategoria());
    }

    private void mostrarOpcionesCategoria(Categoria categoria) {
        CharSequence[] opciones = {"Editar Categoría", "Eliminar Categoría"};
        new AlertDialog.Builder(this)
                .setTitle(categoria.getNombre())
                .setItems(opciones, (dialog, which) -> {
                    if (which == 0) {
                        editarCategoriaDialog(categoria);
                    } else {
                        viewModel.deleteCategoria(categoria);
                        Toast.makeText(this, "Categoría eliminada", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void editarCategoriaDialog(Categoria categoria) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Editar Categoría");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final EditText etNombre = new EditText(this);
        etNombre.setText(categoria.getNombre());
        layout.addView(etNombre);

        final EditText etDesc = new EditText(this);
        etDesc.setText(categoria.getDescripcion());
        layout.addView(etDesc);

        builder.setView(layout);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            categoria.setNombre(etNombre.getText().toString().trim());
            categoria.setDescripcion(etDesc.getText().toString().trim());
            viewModel.updateCategoria(categoria);
            Toast.makeText(this, "Categoría actualizada", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void mostrarDialogoNuevaCategoria() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nueva Categoría");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final EditText etNombre = new EditText(this);
        etNombre.setHint("Nombre de Categoría (ej. Panadería)");
        layout.addView(etNombre);

        final EditText etDesc = new EditText(this);
        etDesc.setHint("Descripción (ej. Panes, galletas, roscas)");
        layout.addView(etDesc);

        builder.setView(layout);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String nombre = etNombre.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();

            if (nombre.isEmpty()) {
                Toast.makeText(this, "El nombre de categoría es obligatorio", Toast.LENGTH_SHORT).show();
                return;
            }

            Categoria categoria = new Categoria(nombre, desc.isEmpty() ? "Categoría general" : desc);
            viewModel.insertCategoria(categoria);
            Toast.makeText(this, "Categoría creada exitosamente", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    class CategoriaAdapter extends RecyclerView.Adapter<CategoriaAdapter.CategoriaViewHolder> {
        private List<Categoria> categorias = new ArrayList<>();

        public void setCategorias(List<Categoria> categorias) {
            this.categorias = categorias;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public CategoriaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
            return new CategoriaViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull CategoriaViewHolder holder, int position) {
            Categoria cat = categorias.get(position);
            holder.text1.setText(cat.getNombre());
            holder.text1.setTextColor(holder.itemView.getResources().getColor(R.color.texto_principal, null));
            holder.text2.setText(cat.getDescripcion());
            holder.text2.setTextColor(holder.itemView.getResources().getColor(R.color.texto_secundario, null));

            holder.itemView.setOnClickListener(v -> mostrarOpcionesCategoria(cat));
        }

        @Override
        public int getItemCount() {
            return categorias.size();
        }

        class CategoriaViewHolder extends RecyclerView.ViewHolder {
            TextView text1, text2;

            public CategoriaViewHolder(@NonNull View itemView) {
                super(itemView);
                text1 = itemView.findViewById(android.R.id.text1);
                text2 = itemView.findViewById(android.R.id.text2);
            }
        }
    }
}
