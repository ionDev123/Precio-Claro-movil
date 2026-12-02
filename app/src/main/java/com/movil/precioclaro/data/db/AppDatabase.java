package com.movil.precioclaro.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.movil.precioclaro.data.dao.AppDao;
import com.movil.precioclaro.data.entity.*;

@Database(entities = {
        ProductEntity.class,
        SupplierEntity.class,
        CategoryEntity.class,
        PurchaseEntity.class,
        MovementEntity.class,
        PriceHistoryEntity.class,
        AuditEntity.class
}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase instance;

    public abstract AppDao dao();

    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "precio_claro.db")
                            .fallbackToDestructiveMigration(false)
                            .build();
                }
            }
        }
        return instance;
    }
}
