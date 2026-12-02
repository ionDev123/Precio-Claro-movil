package com.movil.precioclaro.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.movil.precioclaro.api.ApiClient;
import com.movil.precioclaro.api.ApiDtos;
import com.movil.precioclaro.data.dao.AppDao;
import com.movil.precioclaro.data.db.AppDatabase;
import com.movil.precioclaro.data.entity.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PriceClaroRepository {
    public interface SyncCallback {
        void onSuccess(int products, int suppliers, int categories);
        void onHttpError(int status);
        void onFailure(String message);
    }

    private final Application application;
    private final AppDao dao;

    public PriceClaroRepository(Application application) {
        this.application = application;
        dao = AppDatabase.get(application).dao();
    }

    public LiveData<List<ProductEntity>> products() { return dao.products(); }
    public LiveData<List<ProductEntity>> archived() { return dao.archived(); }
    public LiveData<List<SupplierEntity>> suppliers() { return dao.suppliers(); }
    public LiveData<List<CategoryEntity>> categories() { return dao.categories(); }
    public LiveData<List<PurchaseEntity>> purchases(int remoteId) { return dao.purchases(remoteId); }
    public LiveData<List<MovementEntity>> movements(int remoteId) { return dao.movements(remoteId); }
    public LiveData<List<PriceHistoryEntity>> history(int remoteId) { return dao.history(remoteId); }

    public void synchronize(SyncCallback callback) {
        ApiClient.get(application).service().snapshot().enqueue(new Callback<ApiDtos.SnapshotResponse>() {
            @Override
            public void onResponse(Call<ApiDtos.SnapshotResponse> call, Response<ApiDtos.SnapshotResponse> response) {
                if (!response.isSuccessful()) {
                    callback.onHttpError(response.code());
                    return;
                }
                ApiDtos.SnapshotResponse snapshot = response.body();
                if (snapshot == null || snapshot.data == null) {
                    callback.onFailure("El servidor devolvió un snapshot vacío.");
                    return;
                }
                Executors.newSingleThreadExecutor().execute(() -> {
                    reconcile(snapshot.data);
                    callback.onSuccess(snapshot.data.productos.size(), snapshot.data.proveedores.size(), snapshot.data.categorias.size());
                });
            }

            @Override
            public void onFailure(Call<ApiDtos.SnapshotResponse> call, Throwable error) {
                callback.onFailure(error.getMessage() == null ? "No se pudo conectar con la API." : error.getMessage());
            }
        });
    }

    private void reconcile(ApiDtos.SnapshotData snapshot) {
        if (snapshot.categorias != null) {
            for (ApiDtos.CategoryDto remote : snapshot.categorias) {
                CategoryEntity entity = new CategoryEntity();
                entity.remoteId = remote.id;
                entity.name = remote.nombre;
                entity.description = remote.descripcion;
                dao.upsertCategory(entity);
            }
        }

        if (snapshot.proveedores != null) {
            for (ApiDtos.SupplierDto remote : snapshot.proveedores) {
                SupplierEntity entity = new SupplierEntity();
                entity.remoteId = remote.id;
                entity.name = remote.nombre;
                entity.phone = remote.telefono;
                entity.address = remote.direccion;
                entity.email = remote.email;
                dao.upsertSupplier(entity);
            }
        }

        if (snapshot.productos != null) {
            for (ApiDtos.ProductDto remote : snapshot.productos) {
                ProductEntity entity = dao.productByRemoteId(remote.id);
                if (entity == null && remote.codigoBarras != null && !remote.codigoBarras.trim().isEmpty()) {
                    entity = dao.productByBarcode(remote.codigoBarras);
                }
                if (entity == null) entity = new ProductEntity();
                entity.remoteId = remote.id;
                entity.name = remote.nombre;
                entity.image = remote.imagen;
                entity.category = remote.categoria;
                entity.supplier = remote.proveedor;
                entity.barcode = remote.codigoBarras;
                entity.price = remote.precio;
                entity.promotionalPrice = remote.precioPromocional == null ? 0 : remote.precioPromocional;
                entity.averageCost = remote.costoPromedio;
                entity.margin = remote.margen;
                entity.stock = remote.stock;
                entity.minimumStock = remote.stockMinimo;
                entity.lot = remote.lote;
                entity.hasExpiration = remote.tieneVencimiento;
                entity.expirationDate = remote.fechaVencimiento;
                entity.daysToExpire = remote.diasParaVencer;
                entity.status = remote.estado;
                entity.archived = snapshot.productosArchivados != null && snapshot.productosArchivados.contains(remote.id);
                dao.upsertProduct(entity);
            }
        }

        if (snapshot.compras != null) {
            for (ApiDtos.PurchaseDto remote : snapshot.compras) {
                PurchaseEntity entity = new PurchaseEntity();
                entity.remoteId = remote.id;
                entity.productRemoteId = remote.productoId;
                entity.lot = remote.numeroLote;
                entity.purchaseDate = remote.fechaCompra;
                entity.expirationDate = remote.fechaVencimiento;
                entity.quantity = remote.cantidad;
                entity.unitCost = remote.costoUnitario;
                entity.totalCost = remote.costoTotal;
                entity.invoice = remote.numeroFactura;
                entity.supplier = remote.proveedor;
                dao.upsertPurchase(entity);
            }
        }

        if (snapshot.historialPrecios != null) {
            for (ApiDtos.PriceHistoryDto remote : snapshot.historialPrecios) {
                PriceHistoryEntity entity = new PriceHistoryEntity();
                entity.remoteId = remote.id;
                entity.productRemoteId = remote.productoId;
                entity.date = remote.fecha;
                entity.price = remote.precio;
                entity.margin = remote.margen;
                entity.supplier = remote.proveedor;
                dao.upsertHistory(entity);
            }
        }

        if (snapshot.movimientosStock != null) {
            for (ApiDtos.MovementDto remote : snapshot.movimientosStock) {
                MovementEntity entity = new MovementEntity();
                entity.remoteId = remote.id;
                entity.productRemoteId = remote.productoId;
                entity.type = remote.tipo;
                entity.quantity = remote.cantidad;
                entity.previousStock = remote.stockAnterior;
                entity.newStock = remote.stockNuevo;
                entity.reason = remote.motivo;
                entity.user = remote.usuario;
                entity.date = remote.fecha;
                dao.upsertMovement(entity);
            }
        }
    }

    public void createPurchase(int productRemoteId, String lot, String date, String expiration,
                               int quantity, double cost, String invoice, String supplier,
                               Double salePrice, Callback<Object> callback) {
        Map<String, Object> request = new HashMap<>();
        request.put("productoId", productRemoteId);
        request.put("numeroLote", lot);
        request.put("fechaCompra", date);
        if (expiration != null && !expiration.isEmpty()) request.put("fechaVencimiento", expiration);
        request.put("cantidad", quantity);
        request.put("costoUnitario", cost);
        if (invoice != null) request.put("numeroFactura", invoice);
        request.put("proveedor", supplier);
        if (salePrice != null) request.put("nuevoPrecioVenta", salePrice);
        ApiClient.get(application).service().purchase(request).enqueue(callback);
    }

    public void createMovement(int productRemoteId, String type, int quantity, String reason,
                               Callback<Object> callback) {
        Map<String, Object> request = new HashMap<>();
        request.put("productoId", productRemoteId);
        request.put("tipo", type);
        request.put("cantidad", quantity);
        request.put("motivo", reason);
        ApiClient.get(application).service().movement(request).enqueue(callback);
    }

    public void createProduct(Map<String, Object> request, Callback<ApiDtos.ProductDto> callback) {
        ApiClient.get(application).service().createProduct(request).enqueue(callback);
    }

    public void updateProduct(int remoteId, Map<String, Object> request, Callback<ApiDtos.ProductDto> callback) {
        ApiClient.get(application).service().updateProduct(remoteId, request).enqueue(callback);
    }

    public void archiveProduct(int remoteId, boolean archive, Callback<Object> callback) {
        if (archive) ApiClient.get(application).service().archiveProduct(remoteId).enqueue(callback);
        else ApiClient.get(application).service().restoreProduct(remoteId).enqueue(callback);
    }

    public void updatePromotion(int remoteId, Double promo, String start, String end, Callback<ApiDtos.ProductDto> callback) {
        Map<String, Object> request = new HashMap<>();
        request.put("precioPromocional", promo);
        if (start != null) request.put("fechaInicioPromocion", start);
        if (end != null) request.put("fechaFinPromocion", end);
        ApiClient.get(application).service().promotion(remoteId, request).enqueue(callback);
    }

    public void createSupplier(String name, String phone, String address, String email,
                               Callback<ApiDtos.SupplierDto> callback) {
        Map<String, Object> request = new HashMap<>();
        request.put("nombre", name);
        request.put("telefono", phone);
        request.put("direccion", address);
        request.put("email", email);
        ApiClient.get(application).service().createSupplier(request).enqueue(callback);
    }

    public void createCategory(String name, String description, Callback<ApiDtos.CategoryDto> callback) {
        Map<String, Object> request = new HashMap<>();
        request.put("nombre", name);
        request.put("descripcion", description);
        ApiClient.get(application).service().createCategory(request).enqueue(callback);
    }

    public void inviteUser(String email, String role, Callback<Map<String, Object>> callback) {
        Map<String, Object> request = new HashMap<>();
        request.put("email", email);
        request.put("role", role);
        ApiClient.get(application).service().inviteUser(request).enqueue(callback);
    }

    public void loadAudit(Callback<List<Map<String, Object>>> callback) {
        ApiClient.get(application).service().audit().enqueue(callback);
    }

    public void loadUsers(Callback<List<Map<String, Object>>> callback) {
        ApiClient.get(application).service().users().enqueue(callback);
    }
}
