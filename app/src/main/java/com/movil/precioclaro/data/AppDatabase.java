package com.movil.precioclaro.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.movil.precioclaro.data.dao.ProductoDao;
import com.movil.precioclaro.data.entity.Categoria;
import com.movil.precioclaro.data.entity.Compra;
import com.movil.precioclaro.data.entity.Faltante;
import com.movil.precioclaro.data.entity.Fiado;
import com.movil.precioclaro.data.entity.HistorialPrecio;
import com.movil.precioclaro.data.entity.Producto;
import com.movil.precioclaro.data.entity.Proveedor;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Producto.class, Categoria.class, Compra.class, Proveedor.class, HistorialPrecio.class, Fiado.class, Faltante.class}, version = 7, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract ProductoDao productoDao();

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "precio_claro_db")
                            .addMigrations(MIGRATION_5_6, MIGRATION_6_7)
                            .addCallback(sRoomDatabaseCallback)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static final RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                ProductoDao dao = INSTANCE.productoDao();

                // Categorías de la Tienda de Barrio
                dao.insertCategoria(new Categoria("Abarrotes", "Arroz, fideo, azúcar, aceite, harinas"));
                dao.insertCategoria(new Categoria("Lácteos", "Leche, queso, yogur, mantequilla"));
                dao.insertCategoria(new Categoria("Bebidas", "Gaseosas, jugos, aguas, cervezas"));
                dao.insertCategoria(new Categoria("Limpieza", "Detergentes, jabones, lavavajillas"));
                dao.insertCategoria(new Categoria("Panadería & Snacks", "Galletas, panes, papitas, chocolates"));

                // Proveedores iniciales
                dao.insertProveedor(new Proveedor("Distribuidora Pil Bolivia", "77123456", "Av. Blanco Galindo Km 5", "contacto@pil.bo", "Lácteos y quesos"));
                dao.insertProveedor(new Proveedor("CBN Bebidas", "77987654", "Calle Heroínas #456", "pedidos@cbn.bo", "Gaseosas y cervezas"));
                dao.insertProveedor(new Proveedor("Arcor Bolivia", "77334455", "Av. Villazón Km 3", "contacto@arcor.bo", "Galletas y golosinas"));

                // Fiados iniciales de prueba (Cuaderno de deudas del tendero)
                dao.insertFiado(new Fiado("Don Pedro (Vecino Calle 2)", "77112233", "2 leches Pil y 1 bolsa arroz", 27.50, "2026-10-29", false));
                dao.insertFiado(new Fiado("Doña María (Caserita Pan)", "77445566", "1 aceite Fino y 1 fideo", 22.00, "2026-10-28", false));

                // Faltantes iniciales para el preventista
                dao.insertFaltante(new Faltante("Levadura Fresca 500g", 5, "2026-10-30", false));
                dao.insertFaltante(new Faltante("Cerveza Huari 620ml", 2, "2026-10-30", false));

                // Catálogo de Productos Bolivianos Completo
                dao.insertProducto(new Producto("Arroz Gran Grano 1kg", 1, "7771234567890", 25, 12.50, 10.00, "2026-12-15", 0, "", false));
                dao.insertProducto(new Producto("Leche Entera Pil 1L", 2, "7770987654321", 20, 7.50, 6.00, "2026-11-03", 2, "", false)); // Alerta Roja <7d
                dao.insertProducto(new Producto("Aceite Fino 900ml", 1, "7775554443332", 30, 16.00, 12.30, "2026-11-12", 1, "", false)); // Alerta Amarilla
                dao.insertProducto(new Producto("Fideo Lazzaroni 400g", 1, "7778889991110", 25, 6.00, 4.80, "2027-02-28", 0, "", false));
                dao.insertProducto(new Producto("Coca Cola 2L Retornable", 3, "7773332221114", 20, 11.00, 9.10, "2026-12-30", 0, "", true));
                dao.insertProducto(new Producto("Cerveza Paceña 620ml Retornable", 3, "7776665554443", 25, 14.00, 11.20, "2027-04-15", 0, "", true));
                dao.insertProducto(new Producto("Detergente Omo 800g", 4, "7774445556667", 25, 18.50, 14.80, "2027-06-01", 0, "", false));
                dao.insertProducto(new Producto("Galletas Mabel Moraditas", 5, "7772221110009", 30, 4.50, 3.20, "2026-11-08", 1, "", false)); // Alerta Amarilla
                dao.insertProducto(new Producto("Yogur Bebible Pil 1kg", 2, "7779998887776", 20, 12.00, 9.80, "2026-11-05", 2, "", false)); // Alerta Roja
                dao.insertProducto(new Producto("Café Copacabana 250g", 1, "7771112223334", 30, 22.00, 16.90, "2027-05-10", 0, "", false));
            });
        }
    };

    static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE productos ADD COLUMN remoteId INTEGER");
            database.execSQL("ALTER TABLE productos ADD COLUMN stock INTEGER");
            database.execSQL("ALTER TABLE productos ADD COLUMN stockMinimo INTEGER");
            database.execSQL("ALTER TABLE productos ADD COLUMN precioPromocional REAL");
            database.execSQL("ALTER TABLE productos ADD COLUMN fechaInicioPromocion TEXT");
            database.execSQL("ALTER TABLE productos ADD COLUMN fechaFinPromocion TEXT");
        }
    };

    static final Migration MIGRATION_6_7 = new Migration(6, 7) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE categorias ADD COLUMN remoteId INTEGER");
            database.execSQL("ALTER TABLE proveedores ADD COLUMN remoteId INTEGER");
        }
    };
}
