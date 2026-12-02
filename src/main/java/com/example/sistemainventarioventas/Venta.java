package com.example.sistemainventarioventas;

public class Venta {
    private final int idVenta;
    private String fechaHora;
    private double total;
    private double montoRecibido;
    private double cambio;

    public Venta(int idVenta, String fechaHora, double total, double montoRecibido, double cambio) {
        this.idVenta = idVenta;
        this.fechaHora = fechaHora;
        this.total = total;
        this.montoRecibido = montoRecibido;
        this.cambio = cambio;
    }

    public int getIdVenta() {
        return idVenta;
    }

    public String getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(String fechaHora) {
        this.fechaHora = fechaHora;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public double getMontoRecibido() {
        return montoRecibido;
    }

    public void setMontoRecibido(double montoRecibido) {
        this.montoRecibido = montoRecibido;
    }

    public double getCambio() {
        return cambio;
    }

    public void setCambio(double cambio) {
        this.cambio = cambio;
    }

    @Override
    public String toString() {
        return idVenta + "," + fechaHora + "," + total + "," + montoRecibido + "," + cambio;
    }
}