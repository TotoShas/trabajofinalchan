package com.example.sistemainventarioventas;

public class Producto {
    private final int idProducto;
    private int idCategoria;
    private String codigoBarras;
    private String nombre;
    private String categoriaNombre;
    private double precioVenta;
    private int stockActual;
    private boolean activo;

    public Producto(int idProducto, int idCategoria, String codigoBarras, String nombre,
                    String categoriaNombre, double precioVenta, int stockActual, boolean activo) {
        this.idProducto = idProducto;
        this.idCategoria = idCategoria;
        this.codigoBarras = codigoBarras;
        this.nombre = nombre;
        this.categoriaNombre = categoriaNombre;
        this.precioVenta = precioVenta;
        this.stockActual = stockActual;
        this.activo = activo;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(String codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoriaNombre() {
        return categoriaNombre;
    }

    public void setCategoriaNombre(String categoriaNombre) {
        this.categoriaNombre = categoriaNombre;
    }

    public double getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(double precioVenta) {
        this.precioVenta = precioVenta;
    }

    public int getStockActual() {
        return stockActual;
    }

    public void setStockActual(int stockActual) {
        this.stockActual = stockActual;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return nombre + " ($" + precioVenta + " - Stock: " + stockActual + ")";
    }
}