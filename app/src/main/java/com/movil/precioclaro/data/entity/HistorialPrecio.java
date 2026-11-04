package com.movil.precioclaro.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "historial_precios")
public class HistorialPrecio {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int productoId;
    private double precioVenta;
    private double costoPromedio;
    private double margenReal;
    private String fechaCambio;

    public HistorialPrecio(int productoId, double precioVenta, double costoPromedio, double margenReal, String fechaCambio) {
        this.productoId = productoId;
        this.precioVenta = precioVenta;
        this.costoPromedio = costoPromedio;
        this.margenReal = margenReal;
        this.fechaCambio = fechaCambio;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getProductoId() { return productoId; }
    public void setProductoId(int productoId) { this.productoId = productoId; }
    public double getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(double precioVenta) { this.precioVenta = precioVenta; }
    public double getCostoPromedio() { return costoPromedio; }
    public void setCostoPromedio(double costoPromedio) { this.costoPromedio = costoPromedio; }
    public double getMargenReal() { return margenReal; }
    public void setMargenReal(double margenReal) { this.margenReal = margenReal; }
    public String getFechaCambio() { return fechaCambio; }
    public void setFechaCambio(String fechaCambio) { this.fechaCambio = fechaCambio; }
}
