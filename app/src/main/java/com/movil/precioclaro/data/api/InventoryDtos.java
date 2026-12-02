package com.movil.precioclaro.data.api;

import com.google.gson.annotations.SerializedName;

public final class InventoryDtos {
    private InventoryDtos() {}

    public static class CreateProductRequest {
        public Integer id;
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
        public String lote;
        public String proveedor;
        public String codigoBarras;
        public boolean tieneVencimiento;
        public String fechaVencimiento;
        public Integer diasParaVencer;
        public String estado;

        public CreateProductRequest(String nombre, String imagen, String categoria, double precio,
                                    double costoPromedio, double margen, int stock, int stockMinimo,
                                    String lote, String proveedor, String codigoBarras,
                                    boolean tieneVencimiento, String fechaVencimiento, String estado) {
            this.nombre = nombre;
            this.imagen = imagen;
            this.categoria = categoria;
            this.precio = precio;
            this.costoPromedio = costoPromedio;
            this.margen = margen;
            this.stock = stock;
            this.stockMinimo = stockMinimo;
            this.lote = lote;
            this.proveedor = proveedor;
            this.codigoBarras = codigoBarras;
            this.tieneVencimiento = tieneVencimiento;
            this.fechaVencimiento = tieneVencimiento ? fechaVencimiento : null;
            this.estado = estado;
        }
    }

    public static class ProductResponse {
        public int id;
        public String nombre;
        public double precio;
        public Double precioPromocional;
        public String fechaInicioPromocion;
        public String fechaFinPromocion;
        public double costoPromedio;
        public double margen;
        public int stock;
        public int stockMinimo;
        public String codigoBarras;
    }

    public static class PurchaseRequest {
        @SerializedName("productoId") public int productoId;
        @SerializedName("numeroLote") public String numeroLote;
        @SerializedName("fechaCompra") public String fechaCompra;
        @SerializedName("fechaVencimiento") public String fechaVencimiento;
        @SerializedName("cantidad") public int cantidad;
        @SerializedName("costoUnitario") public double costoUnitario;
        @SerializedName("numeroFactura") public String numeroFactura;
        @SerializedName("proveedor") public String proveedor;
        @SerializedName("nuevoPrecioVenta") public Double nuevoPrecioVenta;

        public PurchaseRequest(int productoId, String numeroLote, String fechaCompra,
                               String fechaVencimiento, int cantidad, double costoUnitario,
                               String numeroFactura, String proveedor, Double nuevoPrecioVenta) {
            this.productoId = productoId;
            this.numeroLote = numeroLote;
            this.fechaCompra = fechaCompra;
            this.fechaVencimiento = fechaVencimiento;
            this.cantidad = cantidad;
            this.costoUnitario = costoUnitario;
            this.numeroFactura = numeroFactura;
            this.proveedor = proveedor;
            this.nuevoPrecioVenta = nuevoPrecioVenta;
        }
    }

    public static class PurchaseResponse {
        public Object purchase;
        public int stock;
        public double precio;
    }

    public static class MovementRequest {
        public int productoId;
        public String tipo;
        public int cantidad;
        public String motivo;

        public MovementRequest(int productoId, String tipo, int cantidad, String motivo) {
            this.productoId = productoId;
            this.tipo = tipo;
            this.cantidad = cantidad;
            this.motivo = motivo;
        }
    }

    public static class MovementResponse {
        public int stock;
        public int stockAnterior;
        public int stockNuevo;
    }
}
