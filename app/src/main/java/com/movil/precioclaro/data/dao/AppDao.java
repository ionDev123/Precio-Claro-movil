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
    @Query("SELECT * FROM products WHERE archived = 0 ORDER BY name ASC") LiveData<List<ProductEntity>> products();
    @Query("SELECT * FROM products WHERE archived = 1 ORDER BY name ASC") LiveData<List<ProductEntity>> archived();
    @Query("SELECT * FROM products WHERE remoteId = :remoteId LIMIT 1") ProductEntity productByRemoteId(int remoteId);
    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1") ProductEntity productByBarcode(String barcode);
    @Insert(onConflict = OnConflictStrategy.REPLACE) long upsertProduct(ProductEntity product);

    @Query("SELECT * FROM suppliers ORDER BY name ASC") LiveData<List<SupplierEntity>> suppliers();
    @Insert(onConflict = OnConflictStrategy.REPLACE) long upsertSupplier(SupplierEntity supplier);

    @Query("SELECT * FROM categories ORDER BY name ASC") LiveData<List<CategoryEntity>> categories();
    @Insert(onConflict = OnConflictStrategy.REPLACE) long upsertCategory(CategoryEntity category);

    @Query("SELECT * FROM purchases WHERE productRemoteId = :remoteId ORDER BY purchaseDate DESC") LiveData<List<PurchaseEntity>> purchases(int remoteId);
    @Insert(onConflict = OnConflictStrategy.REPLACE) long upsertPurchase(PurchaseEntity purchase);

    @Query("SELECT * FROM movements WHERE productRemoteId = :remoteId ORDER BY date DESC") LiveData<List<MovementEntity>> movements(int remoteId);
    @Insert(onConflict = OnConflictStrategy.REPLACE) long upsertMovement(MovementEntity movement);

    @Query("SELECT * FROM price_history WHERE productRemoteId = :remoteId ORDER BY date DESC") LiveData<List<PriceHistoryEntity>> history(int remoteId);
    @Insert(onConflict = OnConflictStrategy.REPLACE) long upsertHistory(PriceHistoryEntity history);

    @Query("SELECT * FROM audit_events ORDER BY date DESC LIMIT 500") LiveData<List<AuditEntity>> audit();
    @Insert(onConflict = OnConflictStrategy.REPLACE) long upsertAudit(AuditEntity event);
}
