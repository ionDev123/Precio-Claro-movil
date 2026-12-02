package com.movil.precioclaro.api;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public final class ApiDtos {
    public static class LoginRequest {
        public String email;
        public String password;
        public LoginRequest(String email, String password) { this.email = email; this.password = password; }
    }

    public static class User {
        public int id;
        public String email;
        public String role;
    }

    public static class LoginResponse {
        @SerializedName("accessToken") public String accessToken;
        @SerializedName("expiresAt") public long expiresAt;
        public User user;
    }

    public static class SessionResponse {
        public boolean authenticated;
        public User user;
    }

    public static class SnapshotResponse {
        @SerializedName(value = "initialized") public boolean initialized;
        @SerializedName(value = "revision") public int revision;
        @SerializedName(value = "data", alternate = {"snapshot", "result"}) public SnapshotData data;
    }

    public static class SnapshotData {
        @SerializedName(value = "productos", alternate = {"products", "items"})
        public List<ProductDto> productos = new ArrayList<>();
        @SerializedName(value = "proveedores", alternate = {"suppliers"})
        public List<SupplierDto> proveedores = new ArrayList<>();
        @SerializedName(value = "categorias", alternate = {"categories"})
        public List<CategoryDto> categorias = new ArrayList<>();
        @SerializedName(value = "compras", alternate = {"purchases"})
        public List<PurchaseDto> compras = new ArrayList<>();
        @SerializedName(value = "historialPrecios", alternate = {"priceHistory", "historial_precios"})
        public List<PriceHistoryDto> historialPrecios = new ArrayList<>();
        @SerializedName(value = "movimientosStock", alternate = {"stockMovements", "movimientos_stock", "movements"})
        public List<MovementDto> movimientosStock = new ArrayList<>();
        @SerializedName(value = "productosArchivados", alternate = {"archivedProducts", "productos_archivados", "archived"})
        public List<Integer> productosArchivados = new ArrayList<>();
    }

    public static class ProductDto {
        @SerializedName(value = "id", alternate = {"_id"}) public int id;
        @SerializedName(value = "nombre", alternate = {"name", "title"}) public String nombre;
        @SerializedName(value = "imagen", alternate = {"image", "imgUrl"}) public String imagen;
        @SerializedName(value = "categoria", alternate = {"category", "categoryName"}) public String categoria;
        @SerializedName(value = "precio", alternate = {"price", "salePrice"}) public double precio;
        @SerializedName(value = "precioPromocional", alternate = {"precio_promocional", "promotionalPrice", "promoPrice"}) public Double precioPromocional;
        @SerializedName(value = "fechaInicioPromocion", alternate = {"fecha_inicio_promocion", "promotionStartDate"}) public String fechaInicioPromocion;
        @SerializedName(value = "fechaFinPromocion", alternate = {"fecha_fin_promocion", "promotionEndDate"}) public String fechaFinPromocion;
        @SerializedName(value = "costoPromedio", alternate = {"costo_promedio", "averageCost", "costo", "cost"}) public double costoPromedio;
        @SerializedName(value = "margen", alternate = {"margin"}) public double margen;
        @SerializedName(value = "stock", alternate = {"quantity", "stockActual"}) public int stock;
        @SerializedName(value = "stockMinimo", alternate = {"stock_minimo", "minimumStock", "minStock"}) public int stockMinimo;
        @SerializedName(value = "tieneVencimiento", alternate = {"tiene_vencimiento", "hasExpiration"}) public boolean tieneVencimiento;
        @SerializedName(value = "fechaVencimiento", alternate = {"fecha_vencimiento", "expirationDate"}) public String fechaVencimiento;
        @SerializedName(value = "diasParaVencer", alternate = {"dias_para_vencer", "daysToExpire"}) public Integer diasParaVencer;
        @SerializedName(value = "estado", alternate = {"status", "state"}) public String estado;
        @SerializedName(value = "lote", alternate = {"lot", "batch"}) public String lote;
        @SerializedName(value = "proveedor", alternate = {"supplier", "supplierName"}) public String proveedor;
        @SerializedName(value = "codigoBarras", alternate = {"codigo_barras", "barcode", "codigo", "code"}) public String codigoBarras;
    }

    public static class SupplierDto {
        @SerializedName(value = "id", alternate = {"_id"}) public int id;
        @SerializedName(value = "nombre", alternate = {"name"}) public String nombre;
        @SerializedName(value = "telefono", alternate = {"phone"}) public String telefono;
        @SerializedName(value = "direccion", alternate = {"address"}) public String direccion;
        @SerializedName(value = "email") public String email;
    }
    public static class CategoryDto {
        @SerializedName(value = "id", alternate = {"_id"}) public int id;
        @SerializedName(value = "nombre", alternate = {"name"}) public String nombre;
        @SerializedName(value = "descripcion", alternate = {"description"}) public String descripcion;
        @SerializedName(value = "cantidadProductos", alternate = {"cantidad_productos", "productCount"}) public int cantidadProductos;
    }
    public static class PurchaseDto {
        @SerializedName(value = "id", alternate = {"_id"}) public int id;
        @SerializedName(value = "productoId", alternate = {"producto_id", "productId"}) public int productoId;
        @SerializedName(value = "numeroLote", alternate = {"numero_lote", "lotNumber"}) public String numeroLote;
        @SerializedName(value = "fechaCompra", alternate = {"fecha_compra", "purchaseDate"}) public String fechaCompra;
        @SerializedName(value = "fechaVencimiento", alternate = {"fecha_vencimiento", "expirationDate"}) public String fechaVencimiento;
        @SerializedName(value = "cantidad", alternate = {"quantity"}) public int cantidad;
        @SerializedName(value = "costoUnitario", alternate = {"costo_unitario", "unitCost"}) public double costoUnitario;
        @SerializedName(value = "costoTotal", alternate = {"costo_total", "totalCost"}) public double costoTotal;
        @SerializedName(value = "numeroFactura", alternate = {"numero_factura", "invoiceNumber"}) public String numeroFactura;
        @SerializedName(value = "proveedor", alternate = {"supplier"}) public String proveedor;
    }
    public static class PurchaseResult {
        public PurchaseDto purchase;
        public int stock;
        public double precio;
    }
    public static class PriceHistoryDto {
        @SerializedName(value = "id", alternate = {"_id"}) public int id;
        @SerializedName(value = "productoId", alternate = {"producto_id", "productId"}) public Integer productoId;
        @SerializedName(value = "fecha", alternate = {"date"}) public String fecha;
        @SerializedName(value = "precio", alternate = {"price"}) public double precio;
        @SerializedName(value = "margen", alternate = {"margin"}) public double margen;
        @SerializedName(value = "proveedor", alternate = {"supplier"}) public String proveedor;
    }
    public static class MovementDto {
        @SerializedName(value = "id", alternate = {"_id"}) public int id;
        @SerializedName(value = "productoId", alternate = {"producto_id", "productId"}) public int productoId;
        @SerializedName(value = "tipo", alternate = {"type"}) public String tipo;
        @SerializedName(value = "cantidad", alternate = {"quantity"}) public int cantidad;
        @SerializedName(value = "stockAnterior", alternate = {"stock_anterior", "previousStock"}) public int stockAnterior;
        @SerializedName(value = "stockNuevo", alternate = {"stock_nuevo", "newStock"}) public int stockNuevo;
        @SerializedName(value = "motivo", alternate = {"reason"}) public String motivo;
        @SerializedName(value = "usuario", alternate = {"user"}) public String usuario;
        @SerializedName(value = "fecha", alternate = {"date"}) public String fecha;
    }
}
