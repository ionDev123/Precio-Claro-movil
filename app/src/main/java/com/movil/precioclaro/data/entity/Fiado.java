package com.movil.precioclaro.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "fiados")
public class Fiado {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String clienteNombre;
    private String clienteTelefono;
    private String concepto; // Ej. "2 leches Pil y 1 arroz"
    private double montoDeuda;
    private String fecha;
    private boolean pagado;

    public Fiado(String clienteNombre, String clienteTelefono, String concepto, double montoDeuda, String fecha, boolean pagado) {
        this.clienteNombre = clienteNombre;
        this.clienteTelefono = clienteTelefono;
        this.concepto = concepto;
        this.montoDeuda = montoDeuda;
        this.fecha = fecha;
        this.pagado = pagado;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }
    public String getClienteTelefono() { return clienteTelefono; }
    public void setClienteTelefono(String clienteTelefono) { this.clienteTelefono = clienteTelefono; }
    public String getConcepto() { return concepto; }
    public void setConcepto(String concepto) { this.concepto = concepto; }
    public double getMontoDeuda() { return montoDeuda; }
    public void setMontoDeuda(double montoDeuda) { this.montoDeuda = montoDeuda; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public boolean isPagado() { return pagado; }
    public void setPagado(boolean pagado) { this.pagado = pagado; }
}
