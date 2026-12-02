package com.movil.precioclaro.data.repository;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;

import com.movil.precioclaro.data.AppDatabase;
import com.movil.precioclaro.data.api.ApiClient;
import com.movil.precioclaro.data.api.DataDtos;
import com.movil.precioclaro.data.dao.ProductoDao;
import com.movil.precioclaro.data.entity.Categoria;
import com.movil.precioclaro.data.entity.Compra;
import com.movil.precioclaro.data.entity.Faltante;
import com.movil.precioclaro.data.entity.Fiado;
import com.movil.precioclaro.data.entity.HistorialPrecio;
import com.movil.precioclaro.data.entity.Producto;
import com.movil.precioclaro.data.entity.Proveedor;

import java.util.List;
import java.util.concurrent.Future;

public class ProductoRepository {
    public interface SyncCallback {
        void onSuccess(boolean initialized, int productos, int categorias, int proveedores);
        void onHttpError(int statusCode);
        void onFailure(Throwable error);
    }

    private ProductoDao productoDao;
    private AppDatabase database;
    private Application application;
    private LiveData<List<Producto>> allProductos;
    private LiveData<List<Categoria>> allCategorias;
    private LiveData<List<Proveedor>> allProveedores;
    private LiveData<List<Fiado>> allFiados;
    private LiveData<List<Faltante>> allFaltantes;

    public ProductoRepository(Application application) {
        this.application = application;
        database = AppDatabase.getDatabase(application);
        productoDao = database.productoDao();
        allProductos = productoDao.getAllProductos();
        allCategorias = productoDao.getAllCategorias();
        allProveedores = productoDao.getAllProveedores();
        allFiados = productoDao.getAllFiados();
        allFaltantes = productoDao.getAllFaltantes();
    }

    public LiveData<List<Producto>> getAllProductos() {
        return allProductos;
    }

    public LiveData<List<Categoria>> getAllCategorias() {
        return allCategorias;
    }

    public LiveData<List<Proveedor>> getAllProveedores() {
        return allProveedores;
    }

    public LiveData<List<Fiado>> getAllFiados() {
        return allFiados;
    }

    public LiveData<List<Faltante>> getAllFaltantes() {
        return allFaltantes;
    }

    public LiveData<List<Producto>> searchProductos(String query) {
        return productoDao.searchProductos(query);
    }

    public LiveData<List<HistorialPrecio>> getHistorialByProducto(int productoId) {
        return productoDao.getHistorialByProducto(productoId);
    }

    public Future<Long> insert(Producto producto) {
        return AppDatabase.databaseWriteExecutor.submit(() -> productoDao.insertProducto(producto));
    }

    public void insertCategoria(Categoria categoria) {
        AppDatabase.databaseWriteExecutor.execute(() -> productoDao.insertCategoria(categoria));
    }

    public void updateCategoria(Categoria categoria) {
        AppDatabase.databaseWriteExecutor.execute(() -> productoDao.updateCategoria(categoria));
    }

    public void deleteCategoria(Categoria categoria) {
        AppDatabase.databaseWriteExecutor.execute(() -> productoDao.deleteCategoria(categoria));
    }

    public void insertCompra(Compra compra) {
        AppDatabase.databaseWriteExecutor.execute(() -> productoDao.insertCompra(compra));
    }

    public void insertProveedor(Proveedor proveedor) {
        AppDatabase.databaseWriteExecutor.execute(() -> productoDao.insertProveedor(proveedor));
    }

    public void updateProveedor(Proveedor proveedor) {
        AppDatabase.databaseWriteExecutor.execute(() -> productoDao.updateProveedor(proveedor));
    }

    public void deleteProveedor(Proveedor proveedor) {
        AppDatabase.databaseWriteExecutor.execute(() -> productoDao.deleteProveedor(proveedor));
    }

    public void insertHistorial(HistorialPrecio historial) {
        AppDatabase.databaseWriteExecutor.execute(() -> productoDao.insertHistorial(historial));
    }

    public void insertFiado(Fiado fiado) {
        AppDatabase.databaseWriteExecutor.execute(() -> productoDao.insertFiado(fiado));
    }

    public void updateFiado(Fiado fiado) {
        AppDatabase.databaseWriteExecutor.execute(() -> productoDao.updateFiado(fiado));
    }

    public void insertFaltante(Faltante faltante) {
        AppDatabase.databaseWriteExecutor.execute(() -> productoDao.insertFaltante(faltante));
    }

    public void updateFaltante(Faltante faltante) {
        AppDatabase.databaseWriteExecutor.execute(() -> productoDao.updateFaltante(faltante));
    }

    public void deleteFaltante(Faltante faltante) {
        AppDatabase.databaseWriteExecutor.execute(() -> productoDao.deleteFaltante(faltante));
    }

    public void deleteProducto(Producto producto) {
        AppDatabase.databaseWriteExecutor.execute(() -> productoDao.deleteProducto(producto));
    }

    public Producto findByRemoteId(int remoteId) {
        return productoDao.findByRemoteId(remoteId);
    }

    public void upsertRemote(Producto producto, int remoteId) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Producto existente = productoDao.findByRemoteId(remoteId);
            if (existente != null) producto.setId(existente.getId());
            producto.setRemoteId(remoteId);
            productoDao.insertProducto(producto);
        });
    }

    public void synchronizeSnapshot(SyncCallback callback) {
        ApiClient.getInstance(application).data().readSnapshot().enqueue(new retrofit2.Callback<DataDtos.SnapshotResponse>() {
            @Override
            public void onResponse(retrofit2.Call<DataDtos.SnapshotResponse> call,
                                   retrofit2.Response<DataDtos.SnapshotResponse> response) {
                if (!response.isSuccessful()) {
                    callback.onHttpError(response.code());
                    return;
                }
                DataDtos.SnapshotResponse snapshot = response.body();
                if (snapshot == null || snapshot.data == null) {
                    callback.onFailure(new IllegalStateException("La API devolvió un snapshot vacío."));
                    return;
                }
                if (!snapshot.initialized) {
                    callback.onSuccess(false, 0, 0, 0);
                    return;
                }

                int productosRemotos = snapshot.data.productos == null ? 0 : snapshot.data.productos.size();
                int categoriasRemotas = snapshot.data.categorias == null ? 0 : snapshot.data.categorias.size();
                int proveedoresRemotos = snapshot.data.proveedores == null ? 0 : snapshot.data.proveedores.size();
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    try {
                        database.runInTransaction(() -> aplicarSnapshot(snapshot.data));
                        new Handler(Looper.getMainLooper()).post(() ->
                                callback.onSuccess(true, productosRemotos, categoriasRemotas, proveedoresRemotos));
                    } catch (Exception error) {
                        new Handler(Looper.getMainLooper()).post(() -> callback.onFailure(error));
                    }
                });
            }

            @Override
            public void onFailure(retrofit2.Call<DataDtos.SnapshotResponse> call, Throwable error) {
                callback.onFailure(error);
            }
        });
    }

    private void aplicarSnapshot(DataDtos.SnapshotData snapshot) {
        if (snapshot.categorias != null) {
            for (DataDtos.CategoriaDto remoto : snapshot.categorias) {
                if (remoto.nombre == null || remoto.nombre.trim().isEmpty()) continue;
                Categoria local = productoDao.findCategoriaByRemoteId(remoto.id);
                if (local == null) local = productoDao.findCategoriaByNombre(remoto.nombre);
                if (local == null) local = new Categoria(remoto.nombre, remoto.descripcion);
                local.setNombre(remoto.nombre);
                local.setDescripcion(remoto.descripcion == null ? "" : remoto.descripcion);
                local.setRemoteId(remoto.id);
                local.setId((int) productoDao.insertCategoria(local));
            }
        }

        if (snapshot.proveedores != null) {
            for (DataDtos.ProveedorDto remoto : snapshot.proveedores) {
                if (remoto.nombre == null || remoto.nombre.trim().isEmpty()) continue;
                Proveedor local = productoDao.findProveedorByRemoteId(remoto.id);
                if (local == null && remoto.email != null && !remoto.email.trim().isEmpty()) {
                    local = productoDao.findProveedorByEmail(remoto.email);
                }
                if (local == null) local = productoDao.findProveedorByNombre(remoto.nombre);
                if (local == null) local = new Proveedor(remoto.nombre, remoto.telefono, remoto.direccion, remoto.email, "");
                local.setNombre(remoto.nombre);
                local.setTelefono(remoto.telefono == null ? "" : remoto.telefono);
                local.setDireccion(remoto.direccion == null ? "" : remoto.direccion);
                local.setEmail(remoto.email == null ? "" : remoto.email);
                local.setRemoteId(remoto.id);
                local.setId((int) productoDao.insertProveedor(local));
            }
        }

        if (snapshot.productos != null) {
            for (DataDtos.ProductoDto remoto : snapshot.productos) {
                if (remoto.nombre == null || remoto.nombre.trim().isEmpty()) continue;
                Producto local = productoDao.findByRemoteId(remoto.id);
                if (local == null && remoto.codigoBarras != null && !remoto.codigoBarras.trim().isEmpty()) {
                    local = productoDao.findByCodigoBarras(remoto.codigoBarras);
                }
                Categoria categoria = remoto.categoria == null ? null : productoDao.findCategoriaByNombre(remoto.categoria);
                int categoriaLocalId = categoria == null ? 0 : categoria.getId();
                String fechaVencimiento = remoto.fechaVencimiento == null ? "Sin vencimiento" : remoto.fechaVencimiento;
                int margen = remoto.margen >= 0 && remoto.margen <= 100_000 ? (int) Math.round(remoto.margen) : 0;
                int estadoAlerta = "rojo".equalsIgnoreCase(remoto.estado) ? 2
                        : "amarillo".equalsIgnoreCase(remoto.estado) ? 1 : 0;
                Producto actualizado = new Producto(
                        remoto.nombre,
                        categoriaLocalId,
                        remoto.codigoBarras == null ? "" : remoto.codigoBarras,
                        margen,
                        remoto.precio,
                        remoto.costoPromedio,
                        fechaVencimiento,
                        estadoAlerta,
                        remoto.imagen == null ? "" : remoto.imagen,
                        local != null && local.isEsRetornable()
                );
                if (local != null) actualizado.setId(local.getId());
                actualizado.setRemoteId(remoto.id);
                actualizado.setStock(remoto.stock);
                actualizado.setStockMinimo(remoto.stockMinimo);
                actualizado.setPrecioPromocional(remoto.precioPromocional);
                actualizado.setFechaInicioPromocion(remoto.fechaInicioPromocion);
                actualizado.setFechaFinPromocion(remoto.fechaFinPromocion);
                productoDao.insertProducto(actualizado);
            }
        }
    }
}
