package com.movil.precioclaro.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.movil.precioclaro.data.entity.Categoria;
import com.movil.precioclaro.data.entity.Compra;
import com.movil.precioclaro.data.entity.Faltante;
import com.movil.precioclaro.data.entity.Fiado;
import com.movil.precioclaro.data.entity.HistorialPrecio;
import com.movil.precioclaro.data.entity.Producto;
import com.movil.precioclaro.data.entity.Proveedor;
import com.movil.precioclaro.data.repository.ProductoRepository;
import com.movil.precioclaro.data.repository.ProductoRepository.SyncCallback;

import java.util.List;

public class ProductoViewModel extends AndroidViewModel {
    private ProductoRepository repository;
    private LiveData<List<Producto>> allProductos;
    private LiveData<List<Categoria>> allCategorias;
    private LiveData<List<Proveedor>> allProveedores;
    private LiveData<List<Fiado>> allFiados;
    private LiveData<List<Faltante>> allFaltantes;

    public ProductoViewModel(@NonNull Application application) {
        super(application);
        repository = new ProductoRepository(application);
        allProductos = repository.getAllProductos();
        allCategorias = repository.getAllCategorias();
        allProveedores = repository.getAllProveedores();
        allFiados = repository.getAllFiados();
        allFaltantes = repository.getAllFaltantes();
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
        return repository.searchProductos(query);
    }

    public LiveData<List<HistorialPrecio>> getHistorialByProducto(int productoId) {
        return repository.getHistorialByProducto(productoId);
    }

    public java.util.concurrent.Future<Long> insert(Producto producto) {
        return repository.insert(producto);
    }

    public void insertCategoria(Categoria categoria) {
        repository.insertCategoria(categoria);
    }

    public void updateCategoria(Categoria categoria) {
        repository.updateCategoria(categoria);
    }

    public void deleteCategoria(Categoria categoria) {
        repository.deleteCategoria(categoria);
    }

    public void insertCompra(Compra compra) {
        repository.insertCompra(compra);
    }

    public void insertProveedor(Proveedor proveedor) {
        repository.insertProveedor(proveedor);
    }

    public void updateProveedor(Proveedor proveedor) {
        repository.updateProveedor(proveedor);
    }

    public void deleteProveedor(Proveedor proveedor) {
        repository.deleteProveedor(proveedor);
    }

    public void insertHistorial(HistorialPrecio historial) {
        repository.insertHistorial(historial);
    }

    public void insertFiado(Fiado fiado) {
        repository.insertFiado(fiado);
    }

    public void updateFiado(Fiado fiado) {
        repository.updateFiado(fiado);
    }

    public void insertFaltante(Faltante faltante) {
        repository.insertFaltante(faltante);
    }

    public void updateFaltante(Faltante faltante) {
        repository.updateFaltante(faltante);
    }

    public void deleteFaltante(Faltante faltante) {
        repository.deleteFaltante(faltante);
    }

    public void deleteProducto(Producto producto) {
        repository.deleteProducto(producto);
    }

    public void upsertRemote(Producto producto, int remoteId) {
        repository.upsertRemote(producto, remoteId);
    }

    public void synchronizeRemote(SyncCallback callback) {
        repository.synchronizeSnapshot(callback);
    }
}
