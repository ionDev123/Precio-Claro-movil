package com.movil.precioclaro.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "faltantes")
public class Faltante {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String nombreProducto;
    private int cantidadPedida;
    private String fecha;
    private boolean resuelto;

    public Faltante(String nombreProducto, int cantidadPedida, String fecha, boolean resuelto) {
        this.nombreProducto = nombreProducto;
        this.cantidadPedida = cantidadPedida;
        this.fecha = fecha;
        this.resuelto = resuelto;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }
    public int getCantidadPedida() { return cantidadPedida; }
    public void setCantidadPedida(int cantidadPedida) { this.cantidadPedida = cantidadPedida; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public boolean isResuelto() { return resuelto; }
    public void setResuelto(boolean resuelto) { this.resuelto = resuelto; }
}
