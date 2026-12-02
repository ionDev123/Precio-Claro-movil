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
        public boolean initialized;
        public int revision;
        public SnapshotData data;
    }

    public static class SnapshotData {
        public List<ProductDto> productos = new ArrayList<>();
        public List<SupplierDto> proveedores = new ArrayList<>();
        public List<CategoryDto> categorias = new ArrayList<>();
        public List<PurchaseDto> compras = new ArrayList<>();
        public List<PriceHistoryDto> historialPrecios = new ArrayList<>();
        public List<MovementDto> movimientosStock = new ArrayList<>();
        public List<Integer> productosArchivados = new ArrayList<>();
    }

    public static class ProductDto {
        public int id;
        public String nombre;
        public String imagen;
        public String categoria;
        public double precio;
        public Double precioPromocional;
        public String fechaInicioPromocion;
        public String fechaFinPromocion;
        public double costoPromedio;
        public double margen;
        public int stock;
        public int stockMinimo;
        public boolean tieneVencimiento;
        public String fechaVencimiento;
        public Integer diasParaVencer;
        public String estado;
        public String lote;
        public String proveedor;
        public String codigoBarras;
    }

    public static class SupplierDto { public int id; public String nombre; public String telefono; public String direccion; public String email; }
    public static class CategoryDto { public int id; public String nombre; public String descripcion; public int cantidadProductos; }
    public static class PurchaseDto { public int id; public int productoId; public String numeroLote; public String fechaCompra; public String fechaVencimiento; public int cantidad; public double costoUnitario; public double costoTotal; public String numeroFactura; public String proveedor; }
    public static class PriceHistoryDto { public int id; public Integer productoId; public String fecha; public double precio; public double margen; public String proveedor; }
    public static class MovementDto { public int id; public int productoId; public String tipo; public int cantidad; public int stockAnterior; public int stockNuevo; public String motivo; public String usuario; public String fecha; }
}
