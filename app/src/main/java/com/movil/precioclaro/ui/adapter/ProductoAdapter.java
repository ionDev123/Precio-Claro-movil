package com.movil.precioclaro.ui.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.movil.precioclaro.R;
import com.movil.precioclaro.data.entity.Producto;
import com.movil.precioclaro.databinding.ItemProductoBinding;
import com.movil.precioclaro.ui.DetalleActivity;
import com.movil.precioclaro.ui.EtiquetasActivity;
import com.movil.precioclaro.ui.OfertasActivity;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    private List<Producto> productos = new ArrayList<>();

    public void setProductos(List<Producto> productos) {
        this.productos = productos;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductoBinding binding = ItemProductoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ProductoViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto producto = productos.get(position);
        holder.bind(producto);
    }

    @Override
    public int getItemCount() {
        return productos.size();
    }

    static class ProductoViewHolder extends RecyclerView.ViewHolder {
        private final ItemProductoBinding binding;

        public ProductoViewHolder(@NonNull ItemProductoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Producto producto) {
            binding.tvNombreProducto.setText(producto.getNombre());
            binding.tvPrecio.setText(String.format(Locale.getDefault(), "Bs. %.2f", producto.getPrecioActual()));
            binding.tvCosto.setText(String.format(Locale.getDefault(), "Costo: Bs. %.2f", producto.getCostoPromedio()));
            binding.tvVencimiento.setText("Vence: " + producto.getFechaVencimiento());

            if (producto.isEsRetornable()) {
                binding.tvRetornableBadge.setVisibility(View.VISIBLE);
            } else {
                binding.tvRetornableBadge.setVisibility(View.GONE);
            }

            // Cargar Foto del Producto si existe
            boolean tieneFotoValida = false;
            if (producto.getRutaImagen() != null && !producto.getRutaImagen().isEmpty()) {
                try {
                    Uri uri = Uri.parse(producto.getRutaImagen());
                    if ("file".equals(uri.getScheme()) || uri.getScheme() == null) {
                        File file = new File(uri.getPath() != null ? uri.getPath() : producto.getRutaImagen());
                        if (file.exists()) {
                            binding.ivFotoProducto.setScaleType(ImageView.ScaleType.CENTER_CROP);
                            binding.ivFotoProducto.setPadding(0, 0, 0, 0);
                            binding.ivFotoProducto.setImageURI(Uri.fromFile(file));
                            tieneFotoValida = true;
                        }
                    } else {
                        binding.ivFotoProducto.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        binding.ivFotoProducto.setPadding(0, 0, 0, 0);
                        binding.ivFotoProducto.setImageURI(uri);
                        tieneFotoValida = true;
                    }
                } catch (Exception ignored) {}
            }

            if (!tieneFotoValida) {
                binding.ivFotoProducto.setScaleType(ImageView.ScaleType.FIT_CENTER);
                binding.ivFotoProducto.setPadding(12, 12, 12, 12);
                binding.ivFotoProducto.setImageResource(R.drawable.ic_logo_vector);
            }

            // Margen
            double margen = 0;
            if (producto.getPrecioActual() > 0) {
                margen = ((producto.getPrecioActual() - producto.getCostoPromedio()) / producto.getPrecioActual()) * 100;
            }
            binding.tvMargenChip.setText(String.format(Locale.getDefault(), "+%.0f%% Margen", margen));

            // Alerta
            int colorRes = Color.parseColor("#10B981"); // Verde
            if (producto.getEstadoAlerta() == 2) {
                colorRes = Color.parseColor("#EF4444"); // Rojo
            } else if (producto.getEstadoAlerta() == 1) {
                colorRes = Color.parseColor("#F59E0B"); // Amarillo
            }
            binding.viewAlerta.setBackgroundColor(colorRes);

            Context context = itemView.getContext();

            itemView.setOnClickListener(v -> {
                Intent intent = new Intent(context, DetalleActivity.class);
                intent.putExtra("producto_id", producto.getId());
                intent.putExtra("producto_remote_id", producto.getRemoteId() != null ? producto.getRemoteId() : 0);
                intent.putExtra("producto_nombre", producto.getNombre());
                intent.putExtra("producto_precio", producto.getPrecioActual());
                intent.putExtra("producto_costo", producto.getCostoPromedio());
                intent.putExtra("producto_codigo", producto.getCodigoBarras());
                intent.putExtra("producto_vencimiento", producto.getFechaVencimiento());
                intent.putExtra("producto_foto", producto.getRutaImagen());
                intent.putExtra("producto_alerta", producto.getEstadoAlerta());
                intent.putExtra("producto_retornable", producto.isEsRetornable());
                context.startActivity(intent);
            });

            binding.btnEtiqueta.setOnClickListener(v -> {
                Intent intent = new Intent(context, EtiquetasActivity.class);
                intent.putExtra("producto_nombre", producto.getNombre());
                intent.putExtra("producto_precio", producto.getPrecioActual());
                intent.putExtra("producto_codigo", producto.getCodigoBarras());
                context.startActivity(intent);
            });

            binding.btnOferta.setOnClickListener(v -> {
                Intent intent = new Intent(context, OfertasActivity.class);
                intent.putExtra("producto_nombre", producto.getNombre());
                intent.putExtra("producto_precio", producto.getPrecioActual());
                context.startActivity(intent);
            });
        }
    }
}
