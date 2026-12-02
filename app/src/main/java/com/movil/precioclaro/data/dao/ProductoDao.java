package com.movil.precioclaro.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.movil.precioclaro.data.entity.Categoria;
import com.movil.precioclaro.data.entity.Compra;
import com.movil.precioclaro.data.entity.Faltante;
import com.movil.precioclaro.data.entity.Fiado;
import com.movil.precioclaro.data.entity.HistorialPrecio;
import com.movil.precioclaro.data.entity.Producto;
import com.movil.precioclaro.data.entity.Proveedor;

import java.util.List;

@Dao
public interface ProductoDao {

    @Query("SELECT * FROM productos ORDER BY nombre ASC")
    LiveData<List<Producto>> getAllProductos();

    @Query("SELECT * FROM productos WHERE nombre LIKE '%' || :query || '%' OR codigoBarras LIKE '%' || :query || '%'")
    LiveData<List<Producto>> searchProductos(String query);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertProducto(Producto producto);

    @Update
    void updateProducto(Producto producto);

    @Delete
    void deleteProducto(Producto producto);

    @Query("SELECT * FROM categorias")
    LiveData<List<Categoria>> getAllCategorias();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertCategoria(Categoria categoria);

    @Update
    void updateCategoria(Categoria categoria);

    @Delete
    void deleteCategoria(Categoria categoria);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertCompra(Compra compra);

    @Query("SELECT * FROM proveedores")
    LiveData<List<Proveedor>> getAllProveedores();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertProveedor(Proveedor proveedor);

    @Update
    void updateProveedor(Proveedor proveedor);

    @Delete
    void deleteProveedor(Proveedor proveedor);

    @Query("SELECT * FROM historial_precios WHERE productoId = :productoId ORDER BY fechaCambio DESC")
    LiveData<List<HistorialPrecio>> getHistorialByProducto(int productoId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertHistorial(HistorialPrecio historial);

    @Query("SELECT * FROM fiados ORDER BY pagado ASC, id DESC")
    LiveData<List<Fiado>> getAllFiados();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertFiado(Fiado fiado);

    @Update
    void updateFiado(Fiado fiado);

    @Query("SELECT * FROM faltantes ORDER BY resuelto ASC, id DESC")
    LiveData<List<Faltante>> getAllFaltantes();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertFaltante(Faltante faltante);

    @Update
    void updateFaltante(Faltante faltante);

    @Delete
    void deleteFaltante(Faltante faltante);

    @Query("SELECT * FROM productos WHERE remoteId = :remoteId LIMIT 1")
    Producto findByRemoteId(int remoteId);
}
