package com.movil.precioclaro.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.movil.precioclaro.data.AppDatabase;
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
    private ProductoDao productoDao;
    private LiveData<List<Producto>> allProductos;
    private LiveData<List<Categoria>> allCategorias;
    private LiveData<List<Proveedor>> allProveedores;
    private LiveData<List<Fiado>> allFiados;
    private LiveData<List<Faltante>> allFaltantes;

    public ProductoRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        productoDao = db.productoDao();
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
}
