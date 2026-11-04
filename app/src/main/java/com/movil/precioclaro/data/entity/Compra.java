package com.movil.precioclaro.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "compras")
public class Compra {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int productoId;
    private String numeroLote;
    private String fechaCompra;
    private String fechaVencimiento;
    private double costoUnitario;

    public Compra(int productoId, String numeroLote, String fechaCompra, String fechaVencimiento, double costoUnitario) {
        this.productoId = productoId;
        this.numeroLote = numeroLote;
        this.fechaCompra = fechaCompra;
        this.fechaVencimiento = fechaVencimiento;
        this.costoUnitario = costoUnitario;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getProductoId() { return productoId; }
    public void setProductoId(int productoId) { this.productoId = productoId; }
    public String getNumeroLote() { return numeroLote; }
    public void setNumeroLote(String numeroLote) { this.numeroLote = numeroLote; }
    public String getFechaCompra() { return fechaCompra; }
    public void setFechaCompra(String fechaCompra) { this.fechaCompra = fechaCompra; }
    public String getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(String fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }
    public double getCostoUnitario() { return costoUnitario; }
    public void setCostoUnitario(double costoUnitario) { this.costoUnitario = costoUnitario; }
}
