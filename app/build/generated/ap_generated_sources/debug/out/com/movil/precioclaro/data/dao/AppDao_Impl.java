package com.movil.precioclaro.data.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.movil.precioclaro.data.entity.AuditEntity;
import com.movil.precioclaro.data.entity.CategoryEntity;
import com.movil.precioclaro.data.entity.MovementEntity;
import com.movil.precioclaro.data.entity.PriceHistoryEntity;
import com.movil.precioclaro.data.entity.ProductEntity;
import com.movil.precioclaro.data.entity.PurchaseEntity;
import com.movil.precioclaro.data.entity.SupplierEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDao_Impl implements AppDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ProductEntity> __insertionAdapterOfProductEntity;

  private final EntityInsertionAdapter<SupplierEntity> __insertionAdapterOfSupplierEntity;

  private final EntityInsertionAdapter<CategoryEntity> __insertionAdapterOfCategoryEntity;

  private final EntityInsertionAdapter<PurchaseEntity> __insertionAdapterOfPurchaseEntity;

  private final EntityInsertionAdapter<MovementEntity> __insertionAdapterOfMovementEntity;

  private final EntityInsertionAdapter<PriceHistoryEntity> __insertionAdapterOfPriceHistoryEntity;

  private final EntityInsertionAdapter<AuditEntity> __insertionAdapterOfAuditEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteDuplicateSuppliers;

  private final SharedSQLiteStatement __preparedStmtOfDeleteDuplicateCategories;

  private final SharedSQLiteStatement __preparedStmtOfDeleteDuplicatePriceHistory;

  public AppDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfProductEntity = new EntityInsertionAdapter<ProductEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `products` (`id`,`remoteId`,`name`,`image`,`category`,`supplier`,`barcode`,`price`,`promotionalPrice`,`averageCost`,`margin`,`stock`,`minimumStock`,`lot`,`hasExpiration`,`expirationDate`,`daysToExpire`,`status`,`archived`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ProductEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.remoteId == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.remoteId);
        }
        if (entity.name == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.name);
        }
        if (entity.image == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.image);
        }
        if (entity.category == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.category);
        }
        if (entity.supplier == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.supplier);
        }
        if (entity.barcode == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.barcode);
        }
        statement.bindDouble(8, entity.price);
        statement.bindDouble(9, entity.promotionalPrice);
        statement.bindDouble(10, entity.averageCost);
        statement.bindDouble(11, entity.margin);
        statement.bindLong(12, entity.stock);
        statement.bindLong(13, entity.minimumStock);
        if (entity.lot == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.lot);
        }
        final int _tmp = entity.hasExpiration ? 1 : 0;
        statement.bindLong(15, _tmp);
        if (entity.expirationDate == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, entity.expirationDate);
        }
        if (entity.daysToExpire == null) {
          statement.bindNull(17);
        } else {
          statement.bindLong(17, entity.daysToExpire);
        }
        if (entity.status == null) {
          statement.bindNull(18);
        } else {
          statement.bindString(18, entity.status);
        }
        final int _tmp_1 = entity.archived ? 1 : 0;
        statement.bindLong(19, _tmp_1);
      }
    };
    this.__insertionAdapterOfSupplierEntity = new EntityInsertionAdapter<SupplierEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `suppliers` (`id`,`remoteId`,`name`,`phone`,`address`,`email`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final SupplierEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.remoteId == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.remoteId);
        }
        if (entity.name == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.name);
        }
        if (entity.phone == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.phone);
        }
        if (entity.address == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.address);
        }
        if (entity.email == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.email);
        }
      }
    };
    this.__insertionAdapterOfCategoryEntity = new EntityInsertionAdapter<CategoryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `categories` (`id`,`remoteId`,`name`,`description`) VALUES (nullif(?, 0),?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final CategoryEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.remoteId == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.remoteId);
        }
        if (entity.name == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.name);
        }
        if (entity.description == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.description);
        }
      }
    };
    this.__insertionAdapterOfPurchaseEntity = new EntityInsertionAdapter<PurchaseEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `purchases` (`id`,`remoteId`,`productRemoteId`,`lot`,`purchaseDate`,`expirationDate`,`quantity`,`unitCost`,`totalCost`,`invoice`,`supplier`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final PurchaseEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.remoteId == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.remoteId);
        }
        statement.bindLong(3, entity.productRemoteId);
        if (entity.lot == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.lot);
        }
        if (entity.purchaseDate == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.purchaseDate);
        }
        if (entity.expirationDate == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.expirationDate);
        }
        statement.bindLong(7, entity.quantity);
        statement.bindDouble(8, entity.unitCost);
        statement.bindDouble(9, entity.totalCost);
        if (entity.invoice == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.invoice);
        }
        if (entity.supplier == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.supplier);
        }
      }
    };
    this.__insertionAdapterOfMovementEntity = new EntityInsertionAdapter<MovementEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `movements` (`id`,`remoteId`,`productRemoteId`,`type`,`quantity`,`previousStock`,`newStock`,`reason`,`user`,`date`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final MovementEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.remoteId == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.remoteId);
        }
        statement.bindLong(3, entity.productRemoteId);
        if (entity.type == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.type);
        }
        statement.bindLong(5, entity.quantity);
        statement.bindLong(6, entity.previousStock);
        statement.bindLong(7, entity.newStock);
        if (entity.reason == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.reason);
        }
        if (entity.user == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.user);
        }
        if (entity.date == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.date);
        }
      }
    };
    this.__insertionAdapterOfPriceHistoryEntity = new EntityInsertionAdapter<PriceHistoryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `price_history` (`id`,`remoteId`,`productRemoteId`,`date`,`price`,`margin`,`supplier`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final PriceHistoryEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.remoteId == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.remoteId);
        }
        if (entity.productRemoteId == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, entity.productRemoteId);
        }
        if (entity.date == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.date);
        }
        statement.bindDouble(5, entity.price);
        statement.bindDouble(6, entity.margin);
        if (entity.supplier == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.supplier);
        }
      }
    };
    this.__insertionAdapterOfAuditEntity = new EntityInsertionAdapter<AuditEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `audit_events` (`id`,`user`,`action`,`entity`,`entityId`,`detail`,`date`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final AuditEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.user == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.user);
        }
        if (entity.action == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.action);
        }
        if (entity.entity == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.entity);
        }
        if (entity.entityId == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.entityId);
        }
        if (entity.detail == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.detail);
        }
        if (entity.date == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.date);
        }
      }
    };
    this.__preparedStmtOfDeleteDuplicateSuppliers = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM suppliers WHERE id NOT IN (SELECT MIN(id) FROM suppliers GROUP BY LOWER(TRIM(name)))";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteDuplicateCategories = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM categories WHERE id NOT IN (SELECT MIN(id) FROM categories GROUP BY LOWER(TRIM(name)))";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteDuplicatePriceHistory = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM price_history WHERE id NOT IN (SELECT MIN(id) FROM price_history GROUP BY productRemoteId, COALESCE(date, ''), price)";
        return _query;
      }
    };
  }

  @Override
  public long upsertProduct(final ProductEntity product) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfProductEntity.insertAndReturnId(product);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void upsertProductsList(final List<ProductEntity> products) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfProductEntity.insert(products);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public long upsertSupplier(final SupplierEntity supplier) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfSupplierEntity.insertAndReturnId(supplier);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void upsertSuppliersList(final List<SupplierEntity> suppliers) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfSupplierEntity.insert(suppliers);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public long upsertCategory(final CategoryEntity category) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfCategoryEntity.insertAndReturnId(category);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void upsertCategoriesList(final List<CategoryEntity> categories) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfCategoryEntity.insert(categories);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public long upsertPurchase(final PurchaseEntity purchase) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfPurchaseEntity.insertAndReturnId(purchase);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public long upsertMovement(final MovementEntity movement) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfMovementEntity.insertAndReturnId(movement);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public long upsertHistory(final PriceHistoryEntity history) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfPriceHistoryEntity.insertAndReturnId(history);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public long upsertAudit(final AuditEntity event) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfAuditEntity.insertAndReturnId(event);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteDuplicateSuppliers() {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteDuplicateSuppliers.acquire();
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteDuplicateSuppliers.release(_stmt);
    }
  }

  @Override
  public void deleteDuplicateCategories() {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteDuplicateCategories.acquire();
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteDuplicateCategories.release(_stmt);
    }
  }

  @Override
  public void deleteDuplicatePriceHistory() {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteDuplicatePriceHistory.acquire();
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteDuplicatePriceHistory.release(_stmt);
    }
  }

  @Override
  public LiveData<List<ProductEntity>> allProducts() {
    final String _sql = "SELECT * FROM products ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"products"}, false, new Callable<List<ProductEntity>>() {
      @Override
      @Nullable
      public List<ProductEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfImage = CursorUtil.getColumnIndexOrThrow(_cursor, "image");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSupplier = CursorUtil.getColumnIndexOrThrow(_cursor, "supplier");
          final int _cursorIndexOfBarcode = CursorUtil.getColumnIndexOrThrow(_cursor, "barcode");
          final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
          final int _cursorIndexOfPromotionalPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "promotionalPrice");
          final int _cursorIndexOfAverageCost = CursorUtil.getColumnIndexOrThrow(_cursor, "averageCost");
          final int _cursorIndexOfMargin = CursorUtil.getColumnIndexOrThrow(_cursor, "margin");
          final int _cursorIndexOfStock = CursorUtil.getColumnIndexOrThrow(_cursor, "stock");
          final int _cursorIndexOfMinimumStock = CursorUtil.getColumnIndexOrThrow(_cursor, "minimumStock");
          final int _cursorIndexOfLot = CursorUtil.getColumnIndexOrThrow(_cursor, "lot");
          final int _cursorIndexOfHasExpiration = CursorUtil.getColumnIndexOrThrow(_cursor, "hasExpiration");
          final int _cursorIndexOfExpirationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expirationDate");
          final int _cursorIndexOfDaysToExpire = CursorUtil.getColumnIndexOrThrow(_cursor, "daysToExpire");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "archived");
          final List<ProductEntity> _result = new ArrayList<ProductEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProductEntity _item;
            _item = new ProductEntity();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _item.remoteId = null;
            } else {
              _item.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
            }
            if (_cursor.isNull(_cursorIndexOfName)) {
              _item.name = null;
            } else {
              _item.name = _cursor.getString(_cursorIndexOfName);
            }
            if (_cursor.isNull(_cursorIndexOfImage)) {
              _item.image = null;
            } else {
              _item.image = _cursor.getString(_cursorIndexOfImage);
            }
            if (_cursor.isNull(_cursorIndexOfCategory)) {
              _item.category = null;
            } else {
              _item.category = _cursor.getString(_cursorIndexOfCategory);
            }
            if (_cursor.isNull(_cursorIndexOfSupplier)) {
              _item.supplier = null;
            } else {
              _item.supplier = _cursor.getString(_cursorIndexOfSupplier);
            }
            if (_cursor.isNull(_cursorIndexOfBarcode)) {
              _item.barcode = null;
            } else {
              _item.barcode = _cursor.getString(_cursorIndexOfBarcode);
            }
            _item.price = _cursor.getDouble(_cursorIndexOfPrice);
            _item.promotionalPrice = _cursor.getDouble(_cursorIndexOfPromotionalPrice);
            _item.averageCost = _cursor.getDouble(_cursorIndexOfAverageCost);
            _item.margin = _cursor.getDouble(_cursorIndexOfMargin);
            _item.stock = _cursor.getInt(_cursorIndexOfStock);
            _item.minimumStock = _cursor.getInt(_cursorIndexOfMinimumStock);
            if (_cursor.isNull(_cursorIndexOfLot)) {
              _item.lot = null;
            } else {
              _item.lot = _cursor.getString(_cursorIndexOfLot);
            }
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfHasExpiration);
            _item.hasExpiration = _tmp != 0;
            if (_cursor.isNull(_cursorIndexOfExpirationDate)) {
              _item.expirationDate = null;
            } else {
              _item.expirationDate = _cursor.getString(_cursorIndexOfExpirationDate);
            }
            if (_cursor.isNull(_cursorIndexOfDaysToExpire)) {
              _item.daysToExpire = null;
            } else {
              _item.daysToExpire = _cursor.getInt(_cursorIndexOfDaysToExpire);
            }
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _item.status = null;
            } else {
              _item.status = _cursor.getString(_cursorIndexOfStatus);
            }
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfArchived);
            _item.archived = _tmp_1 != 0;
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public List<ProductEntity> productsList() {
    final String _sql = "SELECT * FROM products";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfImage = CursorUtil.getColumnIndexOrThrow(_cursor, "image");
      final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
      final int _cursorIndexOfSupplier = CursorUtil.getColumnIndexOrThrow(_cursor, "supplier");
      final int _cursorIndexOfBarcode = CursorUtil.getColumnIndexOrThrow(_cursor, "barcode");
      final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
      final int _cursorIndexOfPromotionalPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "promotionalPrice");
      final int _cursorIndexOfAverageCost = CursorUtil.getColumnIndexOrThrow(_cursor, "averageCost");
      final int _cursorIndexOfMargin = CursorUtil.getColumnIndexOrThrow(_cursor, "margin");
      final int _cursorIndexOfStock = CursorUtil.getColumnIndexOrThrow(_cursor, "stock");
      final int _cursorIndexOfMinimumStock = CursorUtil.getColumnIndexOrThrow(_cursor, "minimumStock");
      final int _cursorIndexOfLot = CursorUtil.getColumnIndexOrThrow(_cursor, "lot");
      final int _cursorIndexOfHasExpiration = CursorUtil.getColumnIndexOrThrow(_cursor, "hasExpiration");
      final int _cursorIndexOfExpirationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expirationDate");
      final int _cursorIndexOfDaysToExpire = CursorUtil.getColumnIndexOrThrow(_cursor, "daysToExpire");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "archived");
      final List<ProductEntity> _result = new ArrayList<ProductEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ProductEntity _item;
        _item = new ProductEntity();
        _item.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfRemoteId)) {
          _item.remoteId = null;
        } else {
          _item.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
        }
        if (_cursor.isNull(_cursorIndexOfName)) {
          _item.name = null;
        } else {
          _item.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfImage)) {
          _item.image = null;
        } else {
          _item.image = _cursor.getString(_cursorIndexOfImage);
        }
        if (_cursor.isNull(_cursorIndexOfCategory)) {
          _item.category = null;
        } else {
          _item.category = _cursor.getString(_cursorIndexOfCategory);
        }
        if (_cursor.isNull(_cursorIndexOfSupplier)) {
          _item.supplier = null;
        } else {
          _item.supplier = _cursor.getString(_cursorIndexOfSupplier);
        }
        if (_cursor.isNull(_cursorIndexOfBarcode)) {
          _item.barcode = null;
        } else {
          _item.barcode = _cursor.getString(_cursorIndexOfBarcode);
        }
        _item.price = _cursor.getDouble(_cursorIndexOfPrice);
        _item.promotionalPrice = _cursor.getDouble(_cursorIndexOfPromotionalPrice);
        _item.averageCost = _cursor.getDouble(_cursorIndexOfAverageCost);
        _item.margin = _cursor.getDouble(_cursorIndexOfMargin);
        _item.stock = _cursor.getInt(_cursorIndexOfStock);
        _item.minimumStock = _cursor.getInt(_cursorIndexOfMinimumStock);
        if (_cursor.isNull(_cursorIndexOfLot)) {
          _item.lot = null;
        } else {
          _item.lot = _cursor.getString(_cursorIndexOfLot);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfHasExpiration);
        _item.hasExpiration = _tmp != 0;
        if (_cursor.isNull(_cursorIndexOfExpirationDate)) {
          _item.expirationDate = null;
        } else {
          _item.expirationDate = _cursor.getString(_cursorIndexOfExpirationDate);
        }
        if (_cursor.isNull(_cursorIndexOfDaysToExpire)) {
          _item.daysToExpire = null;
        } else {
          _item.daysToExpire = _cursor.getInt(_cursorIndexOfDaysToExpire);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfArchived);
        _item.archived = _tmp_1 != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public LiveData<List<ProductEntity>> products() {
    final String _sql = "SELECT * FROM products WHERE archived = 0 ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"products"}, false, new Callable<List<ProductEntity>>() {
      @Override
      @Nullable
      public List<ProductEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfImage = CursorUtil.getColumnIndexOrThrow(_cursor, "image");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSupplier = CursorUtil.getColumnIndexOrThrow(_cursor, "supplier");
          final int _cursorIndexOfBarcode = CursorUtil.getColumnIndexOrThrow(_cursor, "barcode");
          final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
          final int _cursorIndexOfPromotionalPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "promotionalPrice");
          final int _cursorIndexOfAverageCost = CursorUtil.getColumnIndexOrThrow(_cursor, "averageCost");
          final int _cursorIndexOfMargin = CursorUtil.getColumnIndexOrThrow(_cursor, "margin");
          final int _cursorIndexOfStock = CursorUtil.getColumnIndexOrThrow(_cursor, "stock");
          final int _cursorIndexOfMinimumStock = CursorUtil.getColumnIndexOrThrow(_cursor, "minimumStock");
          final int _cursorIndexOfLot = CursorUtil.getColumnIndexOrThrow(_cursor, "lot");
          final int _cursorIndexOfHasExpiration = CursorUtil.getColumnIndexOrThrow(_cursor, "hasExpiration");
          final int _cursorIndexOfExpirationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expirationDate");
          final int _cursorIndexOfDaysToExpire = CursorUtil.getColumnIndexOrThrow(_cursor, "daysToExpire");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "archived");
          final List<ProductEntity> _result = new ArrayList<ProductEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProductEntity _item;
            _item = new ProductEntity();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _item.remoteId = null;
            } else {
              _item.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
            }
            if (_cursor.isNull(_cursorIndexOfName)) {
              _item.name = null;
            } else {
              _item.name = _cursor.getString(_cursorIndexOfName);
            }
            if (_cursor.isNull(_cursorIndexOfImage)) {
              _item.image = null;
            } else {
              _item.image = _cursor.getString(_cursorIndexOfImage);
            }
            if (_cursor.isNull(_cursorIndexOfCategory)) {
              _item.category = null;
            } else {
              _item.category = _cursor.getString(_cursorIndexOfCategory);
            }
            if (_cursor.isNull(_cursorIndexOfSupplier)) {
              _item.supplier = null;
            } else {
              _item.supplier = _cursor.getString(_cursorIndexOfSupplier);
            }
            if (_cursor.isNull(_cursorIndexOfBarcode)) {
              _item.barcode = null;
            } else {
              _item.barcode = _cursor.getString(_cursorIndexOfBarcode);
            }
            _item.price = _cursor.getDouble(_cursorIndexOfPrice);
            _item.promotionalPrice = _cursor.getDouble(_cursorIndexOfPromotionalPrice);
            _item.averageCost = _cursor.getDouble(_cursorIndexOfAverageCost);
            _item.margin = _cursor.getDouble(_cursorIndexOfMargin);
            _item.stock = _cursor.getInt(_cursorIndexOfStock);
            _item.minimumStock = _cursor.getInt(_cursorIndexOfMinimumStock);
            if (_cursor.isNull(_cursorIndexOfLot)) {
              _item.lot = null;
            } else {
              _item.lot = _cursor.getString(_cursorIndexOfLot);
            }
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfHasExpiration);
            _item.hasExpiration = _tmp != 0;
            if (_cursor.isNull(_cursorIndexOfExpirationDate)) {
              _item.expirationDate = null;
            } else {
              _item.expirationDate = _cursor.getString(_cursorIndexOfExpirationDate);
            }
            if (_cursor.isNull(_cursorIndexOfDaysToExpire)) {
              _item.daysToExpire = null;
            } else {
              _item.daysToExpire = _cursor.getInt(_cursorIndexOfDaysToExpire);
            }
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _item.status = null;
            } else {
              _item.status = _cursor.getString(_cursorIndexOfStatus);
            }
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfArchived);
            _item.archived = _tmp_1 != 0;
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<List<ProductEntity>> archived() {
    final String _sql = "SELECT * FROM products WHERE archived = 1 ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"products"}, false, new Callable<List<ProductEntity>>() {
      @Override
      @Nullable
      public List<ProductEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfImage = CursorUtil.getColumnIndexOrThrow(_cursor, "image");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSupplier = CursorUtil.getColumnIndexOrThrow(_cursor, "supplier");
          final int _cursorIndexOfBarcode = CursorUtil.getColumnIndexOrThrow(_cursor, "barcode");
          final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
          final int _cursorIndexOfPromotionalPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "promotionalPrice");
          final int _cursorIndexOfAverageCost = CursorUtil.getColumnIndexOrThrow(_cursor, "averageCost");
          final int _cursorIndexOfMargin = CursorUtil.getColumnIndexOrThrow(_cursor, "margin");
          final int _cursorIndexOfStock = CursorUtil.getColumnIndexOrThrow(_cursor, "stock");
          final int _cursorIndexOfMinimumStock = CursorUtil.getColumnIndexOrThrow(_cursor, "minimumStock");
          final int _cursorIndexOfLot = CursorUtil.getColumnIndexOrThrow(_cursor, "lot");
          final int _cursorIndexOfHasExpiration = CursorUtil.getColumnIndexOrThrow(_cursor, "hasExpiration");
          final int _cursorIndexOfExpirationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expirationDate");
          final int _cursorIndexOfDaysToExpire = CursorUtil.getColumnIndexOrThrow(_cursor, "daysToExpire");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "archived");
          final List<ProductEntity> _result = new ArrayList<ProductEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProductEntity _item;
            _item = new ProductEntity();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _item.remoteId = null;
            } else {
              _item.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
            }
            if (_cursor.isNull(_cursorIndexOfName)) {
              _item.name = null;
            } else {
              _item.name = _cursor.getString(_cursorIndexOfName);
            }
            if (_cursor.isNull(_cursorIndexOfImage)) {
              _item.image = null;
            } else {
              _item.image = _cursor.getString(_cursorIndexOfImage);
            }
            if (_cursor.isNull(_cursorIndexOfCategory)) {
              _item.category = null;
            } else {
              _item.category = _cursor.getString(_cursorIndexOfCategory);
            }
            if (_cursor.isNull(_cursorIndexOfSupplier)) {
              _item.supplier = null;
            } else {
              _item.supplier = _cursor.getString(_cursorIndexOfSupplier);
            }
            if (_cursor.isNull(_cursorIndexOfBarcode)) {
              _item.barcode = null;
            } else {
              _item.barcode = _cursor.getString(_cursorIndexOfBarcode);
            }
            _item.price = _cursor.getDouble(_cursorIndexOfPrice);
            _item.promotionalPrice = _cursor.getDouble(_cursorIndexOfPromotionalPrice);
            _item.averageCost = _cursor.getDouble(_cursorIndexOfAverageCost);
            _item.margin = _cursor.getDouble(_cursorIndexOfMargin);
            _item.stock = _cursor.getInt(_cursorIndexOfStock);
            _item.minimumStock = _cursor.getInt(_cursorIndexOfMinimumStock);
            if (_cursor.isNull(_cursorIndexOfLot)) {
              _item.lot = null;
            } else {
              _item.lot = _cursor.getString(_cursorIndexOfLot);
            }
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfHasExpiration);
            _item.hasExpiration = _tmp != 0;
            if (_cursor.isNull(_cursorIndexOfExpirationDate)) {
              _item.expirationDate = null;
            } else {
              _item.expirationDate = _cursor.getString(_cursorIndexOfExpirationDate);
            }
            if (_cursor.isNull(_cursorIndexOfDaysToExpire)) {
              _item.daysToExpire = null;
            } else {
              _item.daysToExpire = _cursor.getInt(_cursorIndexOfDaysToExpire);
            }
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _item.status = null;
            } else {
              _item.status = _cursor.getString(_cursorIndexOfStatus);
            }
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfArchived);
            _item.archived = _tmp_1 != 0;
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public ProductEntity productByRemoteId(final int remoteId) {
    final String _sql = "SELECT * FROM products WHERE remoteId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, remoteId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfImage = CursorUtil.getColumnIndexOrThrow(_cursor, "image");
      final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
      final int _cursorIndexOfSupplier = CursorUtil.getColumnIndexOrThrow(_cursor, "supplier");
      final int _cursorIndexOfBarcode = CursorUtil.getColumnIndexOrThrow(_cursor, "barcode");
      final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
      final int _cursorIndexOfPromotionalPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "promotionalPrice");
      final int _cursorIndexOfAverageCost = CursorUtil.getColumnIndexOrThrow(_cursor, "averageCost");
      final int _cursorIndexOfMargin = CursorUtil.getColumnIndexOrThrow(_cursor, "margin");
      final int _cursorIndexOfStock = CursorUtil.getColumnIndexOrThrow(_cursor, "stock");
      final int _cursorIndexOfMinimumStock = CursorUtil.getColumnIndexOrThrow(_cursor, "minimumStock");
      final int _cursorIndexOfLot = CursorUtil.getColumnIndexOrThrow(_cursor, "lot");
      final int _cursorIndexOfHasExpiration = CursorUtil.getColumnIndexOrThrow(_cursor, "hasExpiration");
      final int _cursorIndexOfExpirationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expirationDate");
      final int _cursorIndexOfDaysToExpire = CursorUtil.getColumnIndexOrThrow(_cursor, "daysToExpire");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "archived");
      final ProductEntity _result;
      if (_cursor.moveToFirst()) {
        _result = new ProductEntity();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfRemoteId)) {
          _result.remoteId = null;
        } else {
          _result.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
        }
        if (_cursor.isNull(_cursorIndexOfName)) {
          _result.name = null;
        } else {
          _result.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfImage)) {
          _result.image = null;
        } else {
          _result.image = _cursor.getString(_cursorIndexOfImage);
        }
        if (_cursor.isNull(_cursorIndexOfCategory)) {
          _result.category = null;
        } else {
          _result.category = _cursor.getString(_cursorIndexOfCategory);
        }
        if (_cursor.isNull(_cursorIndexOfSupplier)) {
          _result.supplier = null;
        } else {
          _result.supplier = _cursor.getString(_cursorIndexOfSupplier);
        }
        if (_cursor.isNull(_cursorIndexOfBarcode)) {
          _result.barcode = null;
        } else {
          _result.barcode = _cursor.getString(_cursorIndexOfBarcode);
        }
        _result.price = _cursor.getDouble(_cursorIndexOfPrice);
        _result.promotionalPrice = _cursor.getDouble(_cursorIndexOfPromotionalPrice);
        _result.averageCost = _cursor.getDouble(_cursorIndexOfAverageCost);
        _result.margin = _cursor.getDouble(_cursorIndexOfMargin);
        _result.stock = _cursor.getInt(_cursorIndexOfStock);
        _result.minimumStock = _cursor.getInt(_cursorIndexOfMinimumStock);
        if (_cursor.isNull(_cursorIndexOfLot)) {
          _result.lot = null;
        } else {
          _result.lot = _cursor.getString(_cursorIndexOfLot);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfHasExpiration);
        _result.hasExpiration = _tmp != 0;
        if (_cursor.isNull(_cursorIndexOfExpirationDate)) {
          _result.expirationDate = null;
        } else {
          _result.expirationDate = _cursor.getString(_cursorIndexOfExpirationDate);
        }
        if (_cursor.isNull(_cursorIndexOfDaysToExpire)) {
          _result.daysToExpire = null;
        } else {
          _result.daysToExpire = _cursor.getInt(_cursorIndexOfDaysToExpire);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _result.status = null;
        } else {
          _result.status = _cursor.getString(_cursorIndexOfStatus);
        }
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfArchived);
        _result.archived = _tmp_1 != 0;
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public ProductEntity productByBarcode(final String barcode) {
    final String _sql = "SELECT * FROM products WHERE barcode = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (barcode == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, barcode);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfImage = CursorUtil.getColumnIndexOrThrow(_cursor, "image");
      final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
      final int _cursorIndexOfSupplier = CursorUtil.getColumnIndexOrThrow(_cursor, "supplier");
      final int _cursorIndexOfBarcode = CursorUtil.getColumnIndexOrThrow(_cursor, "barcode");
      final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
      final int _cursorIndexOfPromotionalPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "promotionalPrice");
      final int _cursorIndexOfAverageCost = CursorUtil.getColumnIndexOrThrow(_cursor, "averageCost");
      final int _cursorIndexOfMargin = CursorUtil.getColumnIndexOrThrow(_cursor, "margin");
      final int _cursorIndexOfStock = CursorUtil.getColumnIndexOrThrow(_cursor, "stock");
      final int _cursorIndexOfMinimumStock = CursorUtil.getColumnIndexOrThrow(_cursor, "minimumStock");
      final int _cursorIndexOfLot = CursorUtil.getColumnIndexOrThrow(_cursor, "lot");
      final int _cursorIndexOfHasExpiration = CursorUtil.getColumnIndexOrThrow(_cursor, "hasExpiration");
      final int _cursorIndexOfExpirationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expirationDate");
      final int _cursorIndexOfDaysToExpire = CursorUtil.getColumnIndexOrThrow(_cursor, "daysToExpire");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "archived");
      final ProductEntity _result;
      if (_cursor.moveToFirst()) {
        _result = new ProductEntity();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfRemoteId)) {
          _result.remoteId = null;
        } else {
          _result.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
        }
        if (_cursor.isNull(_cursorIndexOfName)) {
          _result.name = null;
        } else {
          _result.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfImage)) {
          _result.image = null;
        } else {
          _result.image = _cursor.getString(_cursorIndexOfImage);
        }
        if (_cursor.isNull(_cursorIndexOfCategory)) {
          _result.category = null;
        } else {
          _result.category = _cursor.getString(_cursorIndexOfCategory);
        }
        if (_cursor.isNull(_cursorIndexOfSupplier)) {
          _result.supplier = null;
        } else {
          _result.supplier = _cursor.getString(_cursorIndexOfSupplier);
        }
        if (_cursor.isNull(_cursorIndexOfBarcode)) {
          _result.barcode = null;
        } else {
          _result.barcode = _cursor.getString(_cursorIndexOfBarcode);
        }
        _result.price = _cursor.getDouble(_cursorIndexOfPrice);
        _result.promotionalPrice = _cursor.getDouble(_cursorIndexOfPromotionalPrice);
        _result.averageCost = _cursor.getDouble(_cursorIndexOfAverageCost);
        _result.margin = _cursor.getDouble(_cursorIndexOfMargin);
        _result.stock = _cursor.getInt(_cursorIndexOfStock);
        _result.minimumStock = _cursor.getInt(_cursorIndexOfMinimumStock);
        if (_cursor.isNull(_cursorIndexOfLot)) {
          _result.lot = null;
        } else {
          _result.lot = _cursor.getString(_cursorIndexOfLot);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfHasExpiration);
        _result.hasExpiration = _tmp != 0;
        if (_cursor.isNull(_cursorIndexOfExpirationDate)) {
          _result.expirationDate = null;
        } else {
          _result.expirationDate = _cursor.getString(_cursorIndexOfExpirationDate);
        }
        if (_cursor.isNull(_cursorIndexOfDaysToExpire)) {
          _result.daysToExpire = null;
        } else {
          _result.daysToExpire = _cursor.getInt(_cursorIndexOfDaysToExpire);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _result.status = null;
        } else {
          _result.status = _cursor.getString(_cursorIndexOfStatus);
        }
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfArchived);
        _result.archived = _tmp_1 != 0;
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public LiveData<List<SupplierEntity>> suppliers() {
    final String _sql = "SELECT * FROM suppliers ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"suppliers"}, false, new Callable<List<SupplierEntity>>() {
      @Override
      @Nullable
      public List<SupplierEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final List<SupplierEntity> _result = new ArrayList<SupplierEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SupplierEntity _item;
            _item = new SupplierEntity();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _item.remoteId = null;
            } else {
              _item.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
            }
            if (_cursor.isNull(_cursorIndexOfName)) {
              _item.name = null;
            } else {
              _item.name = _cursor.getString(_cursorIndexOfName);
            }
            if (_cursor.isNull(_cursorIndexOfPhone)) {
              _item.phone = null;
            } else {
              _item.phone = _cursor.getString(_cursorIndexOfPhone);
            }
            if (_cursor.isNull(_cursorIndexOfAddress)) {
              _item.address = null;
            } else {
              _item.address = _cursor.getString(_cursorIndexOfAddress);
            }
            if (_cursor.isNull(_cursorIndexOfEmail)) {
              _item.email = null;
            } else {
              _item.email = _cursor.getString(_cursorIndexOfEmail);
            }
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public List<SupplierEntity> suppliersList() {
    final String _sql = "SELECT * FROM suppliers";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
      final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
      final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
      final List<SupplierEntity> _result = new ArrayList<SupplierEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final SupplierEntity _item;
        _item = new SupplierEntity();
        _item.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfRemoteId)) {
          _item.remoteId = null;
        } else {
          _item.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
        }
        if (_cursor.isNull(_cursorIndexOfName)) {
          _item.name = null;
        } else {
          _item.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfPhone)) {
          _item.phone = null;
        } else {
          _item.phone = _cursor.getString(_cursorIndexOfPhone);
        }
        if (_cursor.isNull(_cursorIndexOfAddress)) {
          _item.address = null;
        } else {
          _item.address = _cursor.getString(_cursorIndexOfAddress);
        }
        if (_cursor.isNull(_cursorIndexOfEmail)) {
          _item.email = null;
        } else {
          _item.email = _cursor.getString(_cursorIndexOfEmail);
        }
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public SupplierEntity supplierByRemoteId(final int remoteId) {
    final String _sql = "SELECT * FROM suppliers WHERE remoteId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, remoteId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
      final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
      final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
      final SupplierEntity _result;
      if (_cursor.moveToFirst()) {
        _result = new SupplierEntity();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfRemoteId)) {
          _result.remoteId = null;
        } else {
          _result.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
        }
        if (_cursor.isNull(_cursorIndexOfName)) {
          _result.name = null;
        } else {
          _result.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfPhone)) {
          _result.phone = null;
        } else {
          _result.phone = _cursor.getString(_cursorIndexOfPhone);
        }
        if (_cursor.isNull(_cursorIndexOfAddress)) {
          _result.address = null;
        } else {
          _result.address = _cursor.getString(_cursorIndexOfAddress);
        }
        if (_cursor.isNull(_cursorIndexOfEmail)) {
          _result.email = null;
        } else {
          _result.email = _cursor.getString(_cursorIndexOfEmail);
        }
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public SupplierEntity supplierByName(final String name) {
    final String _sql = "SELECT * FROM suppliers WHERE name = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (name == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, name);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
      final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
      final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
      final SupplierEntity _result;
      if (_cursor.moveToFirst()) {
        _result = new SupplierEntity();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfRemoteId)) {
          _result.remoteId = null;
        } else {
          _result.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
        }
        if (_cursor.isNull(_cursorIndexOfName)) {
          _result.name = null;
        } else {
          _result.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfPhone)) {
          _result.phone = null;
        } else {
          _result.phone = _cursor.getString(_cursorIndexOfPhone);
        }
        if (_cursor.isNull(_cursorIndexOfAddress)) {
          _result.address = null;
        } else {
          _result.address = _cursor.getString(_cursorIndexOfAddress);
        }
        if (_cursor.isNull(_cursorIndexOfEmail)) {
          _result.email = null;
        } else {
          _result.email = _cursor.getString(_cursorIndexOfEmail);
        }
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public LiveData<List<CategoryEntity>> categories() {
    final String _sql = "SELECT * FROM categories ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"categories"}, false, new Callable<List<CategoryEntity>>() {
      @Override
      @Nullable
      public List<CategoryEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final List<CategoryEntity> _result = new ArrayList<CategoryEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CategoryEntity _item;
            _item = new CategoryEntity();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _item.remoteId = null;
            } else {
              _item.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
            }
            if (_cursor.isNull(_cursorIndexOfName)) {
              _item.name = null;
            } else {
              _item.name = _cursor.getString(_cursorIndexOfName);
            }
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _item.description = null;
            } else {
              _item.description = _cursor.getString(_cursorIndexOfDescription);
            }
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public List<CategoryEntity> categoriesList() {
    final String _sql = "SELECT * FROM categories";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
      final List<CategoryEntity> _result = new ArrayList<CategoryEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final CategoryEntity _item;
        _item = new CategoryEntity();
        _item.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfRemoteId)) {
          _item.remoteId = null;
        } else {
          _item.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
        }
        if (_cursor.isNull(_cursorIndexOfName)) {
          _item.name = null;
        } else {
          _item.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfDescription)) {
          _item.description = null;
        } else {
          _item.description = _cursor.getString(_cursorIndexOfDescription);
        }
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public CategoryEntity categoryByRemoteId(final int remoteId) {
    final String _sql = "SELECT * FROM categories WHERE remoteId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, remoteId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
      final CategoryEntity _result;
      if (_cursor.moveToFirst()) {
        _result = new CategoryEntity();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfRemoteId)) {
          _result.remoteId = null;
        } else {
          _result.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
        }
        if (_cursor.isNull(_cursorIndexOfName)) {
          _result.name = null;
        } else {
          _result.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfDescription)) {
          _result.description = null;
        } else {
          _result.description = _cursor.getString(_cursorIndexOfDescription);
        }
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public CategoryEntity categoryByName(final String name) {
    final String _sql = "SELECT * FROM categories WHERE name = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (name == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, name);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
      final CategoryEntity _result;
      if (_cursor.moveToFirst()) {
        _result = new CategoryEntity();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfRemoteId)) {
          _result.remoteId = null;
        } else {
          _result.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
        }
        if (_cursor.isNull(_cursorIndexOfName)) {
          _result.name = null;
        } else {
          _result.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfDescription)) {
          _result.description = null;
        } else {
          _result.description = _cursor.getString(_cursorIndexOfDescription);
        }
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public LiveData<List<PurchaseEntity>> allPurchases() {
    final String _sql = "SELECT * FROM purchases ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"purchases"}, false, new Callable<List<PurchaseEntity>>() {
      @Override
      @Nullable
      public List<PurchaseEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfProductRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "productRemoteId");
          final int _cursorIndexOfLot = CursorUtil.getColumnIndexOrThrow(_cursor, "lot");
          final int _cursorIndexOfPurchaseDate = CursorUtil.getColumnIndexOrThrow(_cursor, "purchaseDate");
          final int _cursorIndexOfExpirationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expirationDate");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfUnitCost = CursorUtil.getColumnIndexOrThrow(_cursor, "unitCost");
          final int _cursorIndexOfTotalCost = CursorUtil.getColumnIndexOrThrow(_cursor, "totalCost");
          final int _cursorIndexOfInvoice = CursorUtil.getColumnIndexOrThrow(_cursor, "invoice");
          final int _cursorIndexOfSupplier = CursorUtil.getColumnIndexOrThrow(_cursor, "supplier");
          final List<PurchaseEntity> _result = new ArrayList<PurchaseEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PurchaseEntity _item;
            _item = new PurchaseEntity();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _item.remoteId = null;
            } else {
              _item.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
            }
            _item.productRemoteId = _cursor.getInt(_cursorIndexOfProductRemoteId);
            if (_cursor.isNull(_cursorIndexOfLot)) {
              _item.lot = null;
            } else {
              _item.lot = _cursor.getString(_cursorIndexOfLot);
            }
            if (_cursor.isNull(_cursorIndexOfPurchaseDate)) {
              _item.purchaseDate = null;
            } else {
              _item.purchaseDate = _cursor.getString(_cursorIndexOfPurchaseDate);
            }
            if (_cursor.isNull(_cursorIndexOfExpirationDate)) {
              _item.expirationDate = null;
            } else {
              _item.expirationDate = _cursor.getString(_cursorIndexOfExpirationDate);
            }
            _item.quantity = _cursor.getInt(_cursorIndexOfQuantity);
            _item.unitCost = _cursor.getDouble(_cursorIndexOfUnitCost);
            _item.totalCost = _cursor.getDouble(_cursorIndexOfTotalCost);
            if (_cursor.isNull(_cursorIndexOfInvoice)) {
              _item.invoice = null;
            } else {
              _item.invoice = _cursor.getString(_cursorIndexOfInvoice);
            }
            if (_cursor.isNull(_cursorIndexOfSupplier)) {
              _item.supplier = null;
            } else {
              _item.supplier = _cursor.getString(_cursorIndexOfSupplier);
            }
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<List<PurchaseEntity>> purchases(final int remoteId) {
    final String _sql = "SELECT * FROM purchases WHERE productRemoteId = ? ORDER BY purchaseDate DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, remoteId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"purchases"}, false, new Callable<List<PurchaseEntity>>() {
      @Override
      @Nullable
      public List<PurchaseEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfProductRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "productRemoteId");
          final int _cursorIndexOfLot = CursorUtil.getColumnIndexOrThrow(_cursor, "lot");
          final int _cursorIndexOfPurchaseDate = CursorUtil.getColumnIndexOrThrow(_cursor, "purchaseDate");
          final int _cursorIndexOfExpirationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expirationDate");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfUnitCost = CursorUtil.getColumnIndexOrThrow(_cursor, "unitCost");
          final int _cursorIndexOfTotalCost = CursorUtil.getColumnIndexOrThrow(_cursor, "totalCost");
          final int _cursorIndexOfInvoice = CursorUtil.getColumnIndexOrThrow(_cursor, "invoice");
          final int _cursorIndexOfSupplier = CursorUtil.getColumnIndexOrThrow(_cursor, "supplier");
          final List<PurchaseEntity> _result = new ArrayList<PurchaseEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PurchaseEntity _item;
            _item = new PurchaseEntity();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _item.remoteId = null;
            } else {
              _item.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
            }
            _item.productRemoteId = _cursor.getInt(_cursorIndexOfProductRemoteId);
            if (_cursor.isNull(_cursorIndexOfLot)) {
              _item.lot = null;
            } else {
              _item.lot = _cursor.getString(_cursorIndexOfLot);
            }
            if (_cursor.isNull(_cursorIndexOfPurchaseDate)) {
              _item.purchaseDate = null;
            } else {
              _item.purchaseDate = _cursor.getString(_cursorIndexOfPurchaseDate);
            }
            if (_cursor.isNull(_cursorIndexOfExpirationDate)) {
              _item.expirationDate = null;
            } else {
              _item.expirationDate = _cursor.getString(_cursorIndexOfExpirationDate);
            }
            _item.quantity = _cursor.getInt(_cursorIndexOfQuantity);
            _item.unitCost = _cursor.getDouble(_cursorIndexOfUnitCost);
            _item.totalCost = _cursor.getDouble(_cursorIndexOfTotalCost);
            if (_cursor.isNull(_cursorIndexOfInvoice)) {
              _item.invoice = null;
            } else {
              _item.invoice = _cursor.getString(_cursorIndexOfInvoice);
            }
            if (_cursor.isNull(_cursorIndexOfSupplier)) {
              _item.supplier = null;
            } else {
              _item.supplier = _cursor.getString(_cursorIndexOfSupplier);
            }
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public PurchaseEntity purchaseByRemoteId(final int remoteId) {
    final String _sql = "SELECT * FROM purchases WHERE remoteId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, remoteId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
      final int _cursorIndexOfProductRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "productRemoteId");
      final int _cursorIndexOfLot = CursorUtil.getColumnIndexOrThrow(_cursor, "lot");
      final int _cursorIndexOfPurchaseDate = CursorUtil.getColumnIndexOrThrow(_cursor, "purchaseDate");
      final int _cursorIndexOfExpirationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expirationDate");
      final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
      final int _cursorIndexOfUnitCost = CursorUtil.getColumnIndexOrThrow(_cursor, "unitCost");
      final int _cursorIndexOfTotalCost = CursorUtil.getColumnIndexOrThrow(_cursor, "totalCost");
      final int _cursorIndexOfInvoice = CursorUtil.getColumnIndexOrThrow(_cursor, "invoice");
      final int _cursorIndexOfSupplier = CursorUtil.getColumnIndexOrThrow(_cursor, "supplier");
      final PurchaseEntity _result;
      if (_cursor.moveToFirst()) {
        _result = new PurchaseEntity();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfRemoteId)) {
          _result.remoteId = null;
        } else {
          _result.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
        }
        _result.productRemoteId = _cursor.getInt(_cursorIndexOfProductRemoteId);
        if (_cursor.isNull(_cursorIndexOfLot)) {
          _result.lot = null;
        } else {
          _result.lot = _cursor.getString(_cursorIndexOfLot);
        }
        if (_cursor.isNull(_cursorIndexOfPurchaseDate)) {
          _result.purchaseDate = null;
        } else {
          _result.purchaseDate = _cursor.getString(_cursorIndexOfPurchaseDate);
        }
        if (_cursor.isNull(_cursorIndexOfExpirationDate)) {
          _result.expirationDate = null;
        } else {
          _result.expirationDate = _cursor.getString(_cursorIndexOfExpirationDate);
        }
        _result.quantity = _cursor.getInt(_cursorIndexOfQuantity);
        _result.unitCost = _cursor.getDouble(_cursorIndexOfUnitCost);
        _result.totalCost = _cursor.getDouble(_cursorIndexOfTotalCost);
        if (_cursor.isNull(_cursorIndexOfInvoice)) {
          _result.invoice = null;
        } else {
          _result.invoice = _cursor.getString(_cursorIndexOfInvoice);
        }
        if (_cursor.isNull(_cursorIndexOfSupplier)) {
          _result.supplier = null;
        } else {
          _result.supplier = _cursor.getString(_cursorIndexOfSupplier);
        }
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public LiveData<List<MovementEntity>> movements(final int remoteId) {
    final String _sql = "SELECT * FROM movements WHERE productRemoteId = ? ORDER BY date DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, remoteId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"movements"}, false, new Callable<List<MovementEntity>>() {
      @Override
      @Nullable
      public List<MovementEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfProductRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "productRemoteId");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfPreviousStock = CursorUtil.getColumnIndexOrThrow(_cursor, "previousStock");
          final int _cursorIndexOfNewStock = CursorUtil.getColumnIndexOrThrow(_cursor, "newStock");
          final int _cursorIndexOfReason = CursorUtil.getColumnIndexOrThrow(_cursor, "reason");
          final int _cursorIndexOfUser = CursorUtil.getColumnIndexOrThrow(_cursor, "user");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final List<MovementEntity> _result = new ArrayList<MovementEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MovementEntity _item;
            _item = new MovementEntity();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _item.remoteId = null;
            } else {
              _item.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
            }
            _item.productRemoteId = _cursor.getInt(_cursorIndexOfProductRemoteId);
            if (_cursor.isNull(_cursorIndexOfType)) {
              _item.type = null;
            } else {
              _item.type = _cursor.getString(_cursorIndexOfType);
            }
            _item.quantity = _cursor.getInt(_cursorIndexOfQuantity);
            _item.previousStock = _cursor.getInt(_cursorIndexOfPreviousStock);
            _item.newStock = _cursor.getInt(_cursorIndexOfNewStock);
            if (_cursor.isNull(_cursorIndexOfReason)) {
              _item.reason = null;
            } else {
              _item.reason = _cursor.getString(_cursorIndexOfReason);
            }
            if (_cursor.isNull(_cursorIndexOfUser)) {
              _item.user = null;
            } else {
              _item.user = _cursor.getString(_cursorIndexOfUser);
            }
            if (_cursor.isNull(_cursorIndexOfDate)) {
              _item.date = null;
            } else {
              _item.date = _cursor.getString(_cursorIndexOfDate);
            }
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public MovementEntity movementByRemoteId(final int remoteId) {
    final String _sql = "SELECT * FROM movements WHERE remoteId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, remoteId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
      final int _cursorIndexOfProductRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "productRemoteId");
      final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
      final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
      final int _cursorIndexOfPreviousStock = CursorUtil.getColumnIndexOrThrow(_cursor, "previousStock");
      final int _cursorIndexOfNewStock = CursorUtil.getColumnIndexOrThrow(_cursor, "newStock");
      final int _cursorIndexOfReason = CursorUtil.getColumnIndexOrThrow(_cursor, "reason");
      final int _cursorIndexOfUser = CursorUtil.getColumnIndexOrThrow(_cursor, "user");
      final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
      final MovementEntity _result;
      if (_cursor.moveToFirst()) {
        _result = new MovementEntity();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfRemoteId)) {
          _result.remoteId = null;
        } else {
          _result.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
        }
        _result.productRemoteId = _cursor.getInt(_cursorIndexOfProductRemoteId);
        if (_cursor.isNull(_cursorIndexOfType)) {
          _result.type = null;
        } else {
          _result.type = _cursor.getString(_cursorIndexOfType);
        }
        _result.quantity = _cursor.getInt(_cursorIndexOfQuantity);
        _result.previousStock = _cursor.getInt(_cursorIndexOfPreviousStock);
        _result.newStock = _cursor.getInt(_cursorIndexOfNewStock);
        if (_cursor.isNull(_cursorIndexOfReason)) {
          _result.reason = null;
        } else {
          _result.reason = _cursor.getString(_cursorIndexOfReason);
        }
        if (_cursor.isNull(_cursorIndexOfUser)) {
          _result.user = null;
        } else {
          _result.user = _cursor.getString(_cursorIndexOfUser);
        }
        if (_cursor.isNull(_cursorIndexOfDate)) {
          _result.date = null;
        } else {
          _result.date = _cursor.getString(_cursorIndexOfDate);
        }
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public LiveData<List<PriceHistoryEntity>> history(final int remoteId) {
    final String _sql = "SELECT * FROM price_history WHERE productRemoteId = ? ORDER BY date DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, remoteId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"price_history"}, false, new Callable<List<PriceHistoryEntity>>() {
      @Override
      @Nullable
      public List<PriceHistoryEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfProductRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "productRemoteId");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
          final int _cursorIndexOfMargin = CursorUtil.getColumnIndexOrThrow(_cursor, "margin");
          final int _cursorIndexOfSupplier = CursorUtil.getColumnIndexOrThrow(_cursor, "supplier");
          final List<PriceHistoryEntity> _result = new ArrayList<PriceHistoryEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PriceHistoryEntity _item;
            _item = new PriceHistoryEntity();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _item.remoteId = null;
            } else {
              _item.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
            }
            if (_cursor.isNull(_cursorIndexOfProductRemoteId)) {
              _item.productRemoteId = null;
            } else {
              _item.productRemoteId = _cursor.getInt(_cursorIndexOfProductRemoteId);
            }
            if (_cursor.isNull(_cursorIndexOfDate)) {
              _item.date = null;
            } else {
              _item.date = _cursor.getString(_cursorIndexOfDate);
            }
            _item.price = _cursor.getDouble(_cursorIndexOfPrice);
            _item.margin = _cursor.getDouble(_cursorIndexOfMargin);
            if (_cursor.isNull(_cursorIndexOfSupplier)) {
              _item.supplier = null;
            } else {
              _item.supplier = _cursor.getString(_cursorIndexOfSupplier);
            }
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public PriceHistoryEntity historyByRemoteId(final int remoteId) {
    final String _sql = "SELECT * FROM price_history WHERE remoteId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, remoteId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
      final int _cursorIndexOfProductRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "productRemoteId");
      final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
      final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
      final int _cursorIndexOfMargin = CursorUtil.getColumnIndexOrThrow(_cursor, "margin");
      final int _cursorIndexOfSupplier = CursorUtil.getColumnIndexOrThrow(_cursor, "supplier");
      final PriceHistoryEntity _result;
      if (_cursor.moveToFirst()) {
        _result = new PriceHistoryEntity();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfRemoteId)) {
          _result.remoteId = null;
        } else {
          _result.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
        }
        if (_cursor.isNull(_cursorIndexOfProductRemoteId)) {
          _result.productRemoteId = null;
        } else {
          _result.productRemoteId = _cursor.getInt(_cursorIndexOfProductRemoteId);
        }
        if (_cursor.isNull(_cursorIndexOfDate)) {
          _result.date = null;
        } else {
          _result.date = _cursor.getString(_cursorIndexOfDate);
        }
        _result.price = _cursor.getDouble(_cursorIndexOfPrice);
        _result.margin = _cursor.getDouble(_cursorIndexOfMargin);
        if (_cursor.isNull(_cursorIndexOfSupplier)) {
          _result.supplier = null;
        } else {
          _result.supplier = _cursor.getString(_cursorIndexOfSupplier);
        }
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public PriceHistoryEntity historyByDate(final int productRemoteId, final String date) {
    final String _sql = "SELECT * FROM price_history WHERE productRemoteId = ? AND date = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, productRemoteId);
    _argIndex = 2;
    if (date == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, date);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
      final int _cursorIndexOfProductRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "productRemoteId");
      final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
      final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
      final int _cursorIndexOfMargin = CursorUtil.getColumnIndexOrThrow(_cursor, "margin");
      final int _cursorIndexOfSupplier = CursorUtil.getColumnIndexOrThrow(_cursor, "supplier");
      final PriceHistoryEntity _result;
      if (_cursor.moveToFirst()) {
        _result = new PriceHistoryEntity();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfRemoteId)) {
          _result.remoteId = null;
        } else {
          _result.remoteId = _cursor.getInt(_cursorIndexOfRemoteId);
        }
        if (_cursor.isNull(_cursorIndexOfProductRemoteId)) {
          _result.productRemoteId = null;
        } else {
          _result.productRemoteId = _cursor.getInt(_cursorIndexOfProductRemoteId);
        }
        if (_cursor.isNull(_cursorIndexOfDate)) {
          _result.date = null;
        } else {
          _result.date = _cursor.getString(_cursorIndexOfDate);
        }
        _result.price = _cursor.getDouble(_cursorIndexOfPrice);
        _result.margin = _cursor.getDouble(_cursorIndexOfMargin);
        if (_cursor.isNull(_cursorIndexOfSupplier)) {
          _result.supplier = null;
        } else {
          _result.supplier = _cursor.getString(_cursorIndexOfSupplier);
        }
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public LiveData<List<AuditEntity>> audit() {
    final String _sql = "SELECT * FROM audit_events ORDER BY date DESC LIMIT 500";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"audit_events"}, false, new Callable<List<AuditEntity>>() {
      @Override
      @Nullable
      public List<AuditEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUser = CursorUtil.getColumnIndexOrThrow(_cursor, "user");
          final int _cursorIndexOfAction = CursorUtil.getColumnIndexOrThrow(_cursor, "action");
          final int _cursorIndexOfEntity = CursorUtil.getColumnIndexOrThrow(_cursor, "entity");
          final int _cursorIndexOfEntityId = CursorUtil.getColumnIndexOrThrow(_cursor, "entityId");
          final int _cursorIndexOfDetail = CursorUtil.getColumnIndexOrThrow(_cursor, "detail");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final List<AuditEntity> _result = new ArrayList<AuditEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AuditEntity _item;
            _item = new AuditEntity();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfUser)) {
              _item.user = null;
            } else {
              _item.user = _cursor.getString(_cursorIndexOfUser);
            }
            if (_cursor.isNull(_cursorIndexOfAction)) {
              _item.action = null;
            } else {
              _item.action = _cursor.getString(_cursorIndexOfAction);
            }
            if (_cursor.isNull(_cursorIndexOfEntity)) {
              _item.entity = null;
            } else {
              _item.entity = _cursor.getString(_cursorIndexOfEntity);
            }
            if (_cursor.isNull(_cursorIndexOfEntityId)) {
              _item.entityId = null;
            } else {
              _item.entityId = _cursor.getString(_cursorIndexOfEntityId);
            }
            if (_cursor.isNull(_cursorIndexOfDetail)) {
              _item.detail = null;
            } else {
              _item.detail = _cursor.getString(_cursorIndexOfDetail);
            }
            if (_cursor.isNull(_cursorIndexOfDate)) {
              _item.date = null;
            } else {
              _item.date = _cursor.getString(_cursorIndexOfDate);
            }
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
