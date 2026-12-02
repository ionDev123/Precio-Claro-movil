package com.movil.precioclaro.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.movil.precioclaro.data.entity.*;

import java.util.List;

@Dao
public interface AppDao {
    @Query("SELECT * FROM products ORDER BY name ASC") LiveData<List<ProductEntity>> allProducts();
    @Query("SELECT * FROM products") List<ProductEntity> productsList();
    @Query("SELECT * FROM products WHERE archived = 0 ORDER BY name ASC") LiveData<List<ProductEntity>> products();
    @Query("SELECT * FROM products WHERE archived = 1 ORDER BY name ASC") LiveData<List<ProductEntity>> archived();
    @Query("SELECT * FROM products WHERE remoteId = :remoteId LIMIT 1") ProductEntity productByRemoteId(int remoteId);
    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1") ProductEntity productByBarcode(String barcode);
    @Insert(onConflict = OnConflictStrategy.REPLACE) long upsertProduct(ProductEntity product);
    @Insert(onConflict = OnConflictStrategy.REPLACE) void upsertProductsList(List<ProductEntity> products);

    @Query("SELECT * FROM suppliers ORDER BY name ASC") LiveData<List<SupplierEntity>> suppliers();
    @Query("SELECT * FROM suppliers") List<SupplierEntity> suppliersList();
    @Query("SELECT * FROM suppliers WHERE remoteId = :remoteId LIMIT 1") SupplierEntity supplierByRemoteId(int remoteId);
    @Query("SELECT * FROM suppliers WHERE name = :name LIMIT 1") SupplierEntity supplierByName(String name);
    @Insert(onConflict = OnConflictStrategy.REPLACE) long upsertSupplier(SupplierEntity supplier);
    @Insert(onConflict = OnConflictStrategy.REPLACE) void upsertSuppliersList(List<SupplierEntity> suppliers);
    @Query("DELETE FROM suppliers WHERE id NOT IN (SELECT MIN(id) FROM suppliers GROUP BY LOWER(TRIM(name)))") void deleteDuplicateSuppliers();

    @Query("SELECT * FROM categories ORDER BY name ASC") LiveData<List<CategoryEntity>> categories();
    @Query("SELECT * FROM categories") List<CategoryEntity> categoriesList();
    @Query("SELECT * FROM categories WHERE remoteId = :remoteId LIMIT 1") CategoryEntity categoryByRemoteId(int remoteId);
    @Query("SELECT * FROM categories WHERE name = :name LIMIT 1") CategoryEntity categoryByName(String name);
    @Insert(onConflict = OnConflictStrategy.REPLACE) long upsertCategory(CategoryEntity category);
    @Insert(onConflict = OnConflictStrategy.REPLACE) void upsertCategoriesList(List<CategoryEntity> categories);
    @Query("DELETE FROM categories WHERE id NOT IN (SELECT MIN(id) FROM categories GROUP BY LOWER(TRIM(name)))") void deleteDuplicateCategories();

    @Query("SELECT * FROM purchases ORDER BY id DESC") LiveData<List<PurchaseEntity>> allPurchases();
    @Query("SELECT * FROM purchases WHERE productRemoteId = :remoteId ORDER BY purchaseDate DESC") LiveData<List<PurchaseEntity>> purchases(int remoteId);
    @Query("SELECT * FROM purchases WHERE remoteId = :remoteId LIMIT 1") PurchaseEntity purchaseByRemoteId(int remoteId);
    @Insert(onConflict = OnConflictStrategy.REPLACE) long upsertPurchase(PurchaseEntity purchase);

    @Query("SELECT * FROM movements WHERE productRemoteId = :remoteId ORDER BY date DESC") LiveData<List<MovementEntity>> movements(int remoteId);
    @Query("SELECT * FROM movements WHERE remoteId = :remoteId LIMIT 1") MovementEntity movementByRemoteId(int remoteId);
    @Insert(onConflict = OnConflictStrategy.REPLACE) long upsertMovement(MovementEntity movement);

    @Query("SELECT * FROM price_history WHERE productRemoteId = :remoteId ORDER BY date DESC") LiveData<List<PriceHistoryEntity>> history(int remoteId);
    @Query("SELECT * FROM price_history WHERE remoteId = :remoteId LIMIT 1") PriceHistoryEntity historyByRemoteId(int remoteId);
    @Query("SELECT * FROM price_history WHERE productRemoteId = :productRemoteId AND date = :date LIMIT 1") PriceHistoryEntity historyByDate(int productRemoteId, String date);
    @Insert(onConflict = OnConflictStrategy.REPLACE) long upsertHistory(PriceHistoryEntity history);
    @Query("DELETE FROM price_history WHERE id NOT IN (SELECT MIN(id) FROM price_history GROUP BY productRemoteId, COALESCE(date, ''), price)") void deleteDuplicatePriceHistory();

    @Query("SELECT * FROM audit_events ORDER BY date DESC LIMIT 500") LiveData<List<AuditEntity>> audit();
    @Insert(onConflict = OnConflictStrategy.REPLACE) long upsertAudit(AuditEntity event);
}
