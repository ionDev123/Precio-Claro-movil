package com.movil.precioclaro.data.repository;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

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
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public PriceClaroRepository(Application application) {
        this.application = application;
        dao = AppDatabase.get(application).dao();
    }

    public LiveData<List<ProductEntity>> allProducts() { return dao.allProducts(); }
    public LiveData<List<ProductEntity>> products() { return dao.products(); }
    public LiveData<List<ProductEntity>> archived() { return dao.archived(); }
    public LiveData<List<SupplierEntity>> suppliers() { return dao.suppliers(); }
    public LiveData<List<CategoryEntity>> categories() { return dao.categories(); }
    public LiveData<List<PurchaseEntity>> purchases(int remoteId) { return dao.purchases(remoteId); }
    public LiveData<List<MovementEntity>> movements(int remoteId) { return dao.movements(remoteId); }
    public LiveData<List<PriceHistoryEntity>> history(int remoteId) { return dao.history(remoteId); }

    public void synchronize(SyncCallback callback) {
        ApiClient.get(application).service().snapshot().enqueue(new retrofit2.Callback<com.google.gson.JsonElement>() {
            @Override
            public void onResponse(retrofit2.Call<com.google.gson.JsonElement> call, retrofit2.Response<com.google.gson.JsonElement> response) {
                if (!response.isSuccessful()) {
                    mainHandler.post(() -> callback.onHttpError(response.code()));
                    return;
                }
                com.google.gson.JsonElement json = response.body();
                com.google.gson.Gson gson = new com.google.gson.Gson();
                ApiDtos.SnapshotData data = parseSnapshot(json, gson);
                if (data == null) {
                    mainHandler.post(() -> callback.onFailure("La API devolvió una respuesta vacía."));
                    return;
                }
                Executors.newSingleThreadExecutor().execute(() -> {
                    reconcile(data);
                    int prodCount = data.productos != null ? data.productos.size() : 0;
                    int suppCount = data.proveedores != null ? data.proveedores.size() : 0;
                    int catCount = data.categorias != null ? data.categorias.size() : 0;
                    mainHandler.post(() -> callback.onSuccess(prodCount, suppCount, catCount));
                });
            }

            @Override
            public void onFailure(retrofit2.Call<com.google.gson.JsonElement> call, Throwable error) {
                mainHandler.post(() -> callback.onFailure(error.getMessage() != null
                        ? error.getMessage()
                        : "No se pudo conectar con la API."));
            }
        });
    }

    private ApiDtos.SnapshotData parseSnapshot(com.google.gson.JsonElement json, com.google.gson.Gson gson) {
        ApiDtos.SnapshotData snapshot = new ApiDtos.SnapshotData();
        if (json == null || json.isJsonNull()) return snapshot;

        try {
            if (json.isJsonArray()) {
                java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<List<ApiDtos.ProductDto>>(){}.getType();
                List<ApiDtos.ProductDto> prods = gson.fromJson(json, listType);
                if (prods != null) snapshot.productos.addAll(prods);
                return snapshot;
            }

            if (json.isJsonObject()) {
                com.google.gson.JsonObject obj = json.getAsJsonObject();

                if (obj.has("data") && !obj.get("data").isJsonNull()) {
                    com.google.gson.JsonElement dataElem = obj.get("data");
                    if (dataElem.isJsonObject()) {
                        return parseSnapshot(dataElem, gson);
                    } else if (dataElem.isJsonArray()) {
                        java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<List<ApiDtos.ProductDto>>(){}.getType();
                        List<ApiDtos.ProductDto> prods = gson.fromJson(dataElem, listType);
                        if (prods != null) snapshot.productos.addAll(prods);
                        return snapshot;
                    }
                }

                com.google.gson.JsonElement prodsElem = obj.has("productos") ? obj.get("productos")
                        : (obj.has("products") ? obj.get("products") : obj.get("items"));
                if (prodsElem != null && prodsElem.isJsonArray()) {
                    java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<List<ApiDtos.ProductDto>>(){}.getType();
                    List<ApiDtos.ProductDto> prods = gson.fromJson(prodsElem, listType);
                    if (prods != null) snapshot.productos.addAll(prods);
                }

                com.google.gson.JsonElement suppElem = obj.has("proveedores") ? obj.get("proveedores") : obj.get("suppliers");
                if (suppElem != null && suppElem.isJsonArray()) {
                    java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<List<ApiDtos.SupplierDto>>(){}.getType();
                    List<ApiDtos.SupplierDto> supps = gson.fromJson(suppElem, listType);
                    if (supps != null) snapshot.proveedores.addAll(supps);
                }

                com.google.gson.JsonElement catElem = obj.has("categorias") ? obj.get("categorias") : obj.get("categories");
                if (catElem != null && catElem.isJsonArray()) {
                    java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<List<ApiDtos.CategoryDto>>(){}.getType();
                    List<ApiDtos.CategoryDto> cats = gson.fromJson(catElem, listType);
                    if (cats != null) snapshot.categorias.addAll(cats);
                }

                com.google.gson.JsonElement compElem = obj.has("compras") ? obj.get("compras") : obj.get("purchases");
                if (compElem != null && compElem.isJsonArray()) {
                    java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<List<ApiDtos.PurchaseDto>>(){}.getType();
                    List<ApiDtos.PurchaseDto> comps = gson.fromJson(compElem, listType);
                    if (comps != null) snapshot.compras.addAll(comps);
                }

                com.google.gson.JsonElement histElem = obj.has("historialPrecios") ? obj.get("historialPrecios")
                        : (obj.has("priceHistory") ? obj.get("priceHistory") : obj.get("historial_precios"));
                if (histElem != null && histElem.isJsonArray()) {
                    java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<List<ApiDtos.PriceHistoryDto>>(){}.getType();
                    List<ApiDtos.PriceHistoryDto> hists = gson.fromJson(histElem, listType);
                    if (hists != null) snapshot.historialPrecios.addAll(hists);
                }

                com.google.gson.JsonElement movElem = obj.has("movimientosStock") ? obj.get("movimientosStock")
                        : (obj.has("stockMovements") ? obj.get("stockMovements") : obj.get("movimientos_stock"));
                if (movElem != null && movElem.isJsonArray()) {
                    java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<List<ApiDtos.MovementDto>>(){}.getType();
                    List<ApiDtos.MovementDto> movs = gson.fromJson(movElem, listType);
                    if (movs != null) snapshot.movimientosStock.addAll(movs);
                }

                com.google.gson.JsonElement archElem = obj.has("productosArchivados") ? obj.get("productosArchivados")
                        : (obj.has("archivedProducts") ? obj.get("archivedProducts") : obj.get("productos_archivados"));
                if (archElem != null && archElem.isJsonArray()) {
                    java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<List<Integer>>(){}.getType();
                    List<Integer> archs = gson.fromJson(archElem, listType);
                    if (archs != null) snapshot.productosArchivados.addAll(archs);
                }
            }
        } catch (Exception ignored) { }

        return snapshot;
    }

    private void reconcile(ApiDtos.SnapshotData snapshot) {
        if (snapshot == null) return;
        AppDatabase db = AppDatabase.get(application);

        db.runInTransaction(() -> {
            // 1. Pre-fetch existing categories into memory HashMap
            List<CategoryEntity> existingCategories = dao.categoriesList();
            Map<Integer, CategoryEntity> catRemoteMap = new HashMap<>();
            Map<String, CategoryEntity> catNameMap = new HashMap<>();
            if (existingCategories != null) {
                for (CategoryEntity c : existingCategories) {
                    if (c.remoteId != null && c.remoteId > 0) catRemoteMap.put(c.remoteId, c);
                    if (c.name != null) catNameMap.put(c.name.trim().toLowerCase(), c);
                }
            }

            if (snapshot.categorias != null) {
                List<CategoryEntity> toSave = new java.util.ArrayList<>();
                for (ApiDtos.CategoryDto remote : snapshot.categorias) {
                    if (remote == null) continue;
                    CategoryEntity entity = catRemoteMap.get(remote.id);
                    if (entity == null && remote.nombre != null) {
                        entity = catNameMap.get(remote.nombre.trim().toLowerCase());
                    }
                    if (entity == null) entity = new CategoryEntity();
                    entity.remoteId = remote.id;
                    entity.name = remote.nombre;
                    entity.description = remote.descripcion;
                    toSave.add(entity);
                }
                if (!toSave.isEmpty()) dao.upsertCategoriesList(toSave);
            }

            // 2. Pre-fetch existing suppliers into memory HashMap
            List<SupplierEntity> existingSuppliers = dao.suppliersList();
            Map<Integer, SupplierEntity> suppRemoteMap = new HashMap<>();
            Map<String, SupplierEntity> suppNameMap = new HashMap<>();
            if (existingSuppliers != null) {
                for (SupplierEntity s : existingSuppliers) {
                    if (s.remoteId != null && s.remoteId > 0) suppRemoteMap.put(s.remoteId, s);
                    if (s.name != null) suppNameMap.put(s.name.trim().toLowerCase(), s);
                }
            }

            if (snapshot.proveedores != null) {
                List<SupplierEntity> toSave = new java.util.ArrayList<>();
                for (ApiDtos.SupplierDto remote : snapshot.proveedores) {
                    if (remote == null) continue;
                    SupplierEntity entity = suppRemoteMap.get(remote.id);
                    if (entity == null && remote.nombre != null) {
                        entity = suppNameMap.get(remote.nombre.trim().toLowerCase());
                    }
                    if (entity == null) entity = new SupplierEntity();
                    entity.remoteId = remote.id;
                    entity.name = remote.nombre;
                    entity.phone = remote.telefono;
                    entity.address = remote.direccion;
                    entity.email = remote.email;
                    toSave.add(entity);
                }
                if (!toSave.isEmpty()) dao.upsertSuppliersList(toSave);
            }

            // 3. Pre-fetch existing products into memory HashMap
            List<ProductEntity> existingProducts = dao.productsList();
            Map<Integer, ProductEntity> prodRemoteMap = new HashMap<>();
            Map<String, ProductEntity> prodBarcodeMap = new HashMap<>();
            if (existingProducts != null) {
                for (ProductEntity p : existingProducts) {
                    if (p.remoteId != null && p.remoteId > 0) prodRemoteMap.put(p.remoteId, p);
                    if (p.barcode != null && !p.barcode.trim().isEmpty()) prodBarcodeMap.put(p.barcode.trim(), p);
                }
            }

            if (snapshot.productos != null) {
                List<ProductEntity> toSave = new java.util.ArrayList<>();
                for (ApiDtos.ProductDto remote : snapshot.productos) {
                    if (remote == null) continue;
                    ProductEntity entity = prodRemoteMap.get(remote.id);
                    if (entity == null && remote.codigoBarras != null && !remote.codigoBarras.trim().isEmpty()) {
                        entity = prodBarcodeMap.get(remote.codigoBarras.trim());
                    }
                    if (entity == null) entity = new ProductEntity();
                    entity.remoteId = remote.id;
                    entity.name = remote.nombre != null ? remote.nombre : "Producto #" + remote.id;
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
                    toSave.add(entity);
                }
                if (!toSave.isEmpty()) dao.upsertProductsList(toSave);
            }

            // 4. Reconcile Purchases
            if (snapshot.compras != null) {
                for (ApiDtos.PurchaseDto remote : snapshot.compras) {
                    if (remote == null) continue;
                    PurchaseEntity entity = remote.id > 0 ? dao.purchaseByRemoteId(remote.id) : new PurchaseEntity();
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

            // 5. Reconcile Price History
            if (snapshot.historialPrecios != null) {
                for (ApiDtos.PriceHistoryDto remote : snapshot.historialPrecios) {
                    if (remote == null) continue;
                    PriceHistoryEntity entity = remote.id > 0 ? dao.historyByRemoteId(remote.id) : null;
                    if (entity == null && remote.fecha != null) {
                        entity = dao.historyByDate(remote.productoId, remote.fecha);
                    }
                    if (entity == null) entity = new PriceHistoryEntity();
                    entity.remoteId = remote.id;
                    entity.productRemoteId = remote.productoId;
                    entity.date = remote.fecha;
                    entity.price = remote.precio;
                    entity.margin = remote.margen;
                    entity.supplier = remote.proveedor;
                    dao.upsertHistory(entity);
                }
            }

            // 6. Reconcile Stock Movements
            if (snapshot.movimientosStock != null) {
                for (ApiDtos.MovementDto remote : snapshot.movimientosStock) {
                    if (remote == null) continue;
                    MovementEntity entity = remote.id > 0 ? dao.movementByRemoteId(remote.id) : new MovementEntity();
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

            dao.deleteDuplicateCategories();
            dao.deleteDuplicateSuppliers();
            dao.deleteDuplicatePriceHistory();
        });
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
        if (salePrice != null && salePrice > 0) {
            request.put("nuevoPrecioVenta", salePrice);
            request.put("precio", salePrice);
            request.put("precioVenta", salePrice);
            request.put("actualizarPrecio", true);
        }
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
