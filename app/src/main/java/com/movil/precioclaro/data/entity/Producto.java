package com.movil.precioclaro.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "productos")
public class Producto {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String nombre;
    private int categoriaId;
    private String codigoBarras;
    private int margenDeseado;
    private double precioActual;
    private double costoPromedio;
    private String fechaVencimiento; // YYYY-MM-DD
    private int estadoAlerta; // 0: Verde, 1: Amarillo, 2: Rojo
    private String rutaImagen;
    private boolean esRetornable;

    public Producto(String nombre, int categoriaId, String codigoBarras, int margenDeseado, double precioActual, double costoPromedio, String fechaVencimiento, int estadoAlerta, String rutaImagen, boolean esRetornable) {
        this.nombre = nombre;
        this.categoriaId = categoriaId;
        this.codigoBarras = codigoBarras;
        this.margenDeseado = margenDeseado;
        this.precioActual = precioActual;
        this.costoPromedio = costoPromedio;
        this.fechaVencimiento = fechaVencimiento;
        this.estadoAlerta = estadoAlerta;
        this.rutaImagen = rutaImagen;
        this.esRetornable = esRetornable;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getCategoriaId() { return categoriaId; }
    public void setCategoriaId(int categoriaId) { this.categoriaId = categoriaId; }
    public String getCodigoBarras() { return codigoBarras; }
    public void setCodigoBarras(String codigoBarras) { this.codigoBarras = codigoBarras; }
    public int getMargenDeseado() { return margenDeseado; }
    public void setMargenDeseado(int margenDeseado) { this.margenDeseado = margenDeseado; }
    public double getPrecioActual() { return precioActual; }
    public void setPrecioActual(double precioActual) { this.precioActual = precioActual; }
    public double getCostoPromedio() { return costoPromedio; }
    public void setCostoPromedio(double costoPromedio) { this.costoPromedio = costoPromedio; }
    public String getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(String fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }
    public int getEstadoAlerta() { return estadoAlerta; }
    public void setEstadoAlerta(int estadoAlerta) { this.estadoAlerta = estadoAlerta; }
    public String getRutaImagen() { return rutaImagen; }
    public void setRutaImagen(String rutaImagen) { this.rutaImagen = rutaImagen; }
    public boolean isEsRetornable() { return esRetornable; }
    public void setEsRetornable(boolean esRetornable) { this.esRetornable = esRetornable; }
}
