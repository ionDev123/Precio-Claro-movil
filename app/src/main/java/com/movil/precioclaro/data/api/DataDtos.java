package com.movil.precioclaro.data.api;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public final class DataDtos {
    private DataDtos() {}

    public static class SnapshotResponse {
        @SerializedName("initialized") public boolean initialized;
        @SerializedName("revision") public int revision;
        @SerializedName("data") public SnapshotData data;
    }

    public static class SnapshotData {
        @SerializedName("productos") public List<ProductoDto> productos = new ArrayList<>();
        @SerializedName("proveedores") public List<ProveedorDto> proveedores = new ArrayList<>();
        @SerializedName("categorias") public List<CategoriaDto> categorias = new ArrayList<>();
        @SerializedName("compras") public List<Object> compras = new ArrayList<>();
        @SerializedName("historialPrecios") public List<Object> historialPrecios = new ArrayList<>();
        @SerializedName("movimientosStock") public List<Object> movimientosStock = new ArrayList<>();
        @SerializedName("productosArchivados") public List<Integer> productosArchivados = new ArrayList<>();
    }

    public static class ProductoDto {
        @SerializedName("id") public int id;
        @SerializedName("nombre") public String nombre;
        @SerializedName("imagen") public String imagen;
        @SerializedName("categoria") public String categoria;
        @SerializedName("precio") public double precio;
        @SerializedName("precioPromocional") public Double precioPromocional;
        @SerializedName("fechaInicioPromocion") public String fechaInicioPromocion;
        @SerializedName("fechaFinPromocion") public String fechaFinPromocion;
        @SerializedName("costoPromedio") public double costoPromedio;
        @SerializedName("margen") public double margen;
        @SerializedName("stock") public int stock;
        @SerializedName("stockMinimo") public int stockMinimo;
        @SerializedName("fechaVencimiento") public String fechaVencimiento;
        @SerializedName("tieneVencimiento") public boolean tieneVencimiento;
        @SerializedName("diasParaVencer") public Integer diasParaVencer;
        @SerializedName("lote") public String lote;
        @SerializedName("proveedor") public String proveedor;
        @SerializedName("codigoBarras") public String codigoBarras;
        @SerializedName("estado") public String estado;
    }

    public static class ProveedorDto {
        @SerializedName("id") public int id;
        @SerializedName("nombre") public String nombre;
        @SerializedName("telefono") public String telefono;
        @SerializedName("direccion") public String direccion;
        @SerializedName("email") public String email;
    }

    public static class CategoriaDto {
        @SerializedName("id") public int id;
        @SerializedName("nombre") public String nombre;
        @SerializedName("descripcion") public String descripcion;
        @SerializedName("cantidadProductos") public int cantidadProductos;
    }
}
