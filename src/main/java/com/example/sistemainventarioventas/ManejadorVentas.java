package com.example.sistemainventarioventas;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class ManejadorVentas {
    private ArrayList<Venta> ventas;
    private ArrayList<DetalleVenta> detalles;
    private int siguienteIdVenta;
    private int siguienteIdDetalle;

    private final String archivoVentasCsv;
    private final String archivoDetallesCsv;

    public ManejadorVentas() {
        this("ventas.csv", "detalle_ventas.csv");
    }

    public ManejadorVentas(String archivoVentasCsv, String archivoDetallesCsv) {
        this.archivoVentasCsv = archivoVentasCsv;
        this.archivoDetallesCsv = archivoDetallesCsv;
        ventas = new ArrayList<>();
        detalles = new ArrayList<>();
        siguienteIdVenta = 1;
        siguienteIdDetalle = 1;
        cargarCSV();
    }

    public int getSiguienteIdVenta() {
        return siguienteIdVenta;
    }

    public Venta insertarVenta(double total, double montoRecibido, double cambio, ArrayList<DetalleVenta> carrito) {
        validarDatos(total, montoRecibido, carrito);

        int idVentaActual = siguienteIdVenta;
        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());

        Venta nuevaVenta = new Venta(idVentaActual, fecha, total, montoRecibido, cambio);
        ventas.add(nuevaVenta);
        siguienteIdVenta++;

        for (DetalleVenta item : carrito) {
            detalles.add(new DetalleVenta(
                    siguienteIdDetalle,
                    idVentaActual,
                    item.getIdProducto(),
                    item.getNombreProducto(),
                    item.getCantidad(),
                    item.getPrecioUnitario(),
                    item.getSubtotal()
            ));
            siguienteIdDetalle++;
        }

        guardarCSV();
        return nuevaVenta;
    }

    public ArrayList<Venta> getVentas() {
        cargarCSV();
        return ventas;
    }

    public ArrayList<DetalleVenta> getDetallesPorVenta(int idVenta) {
        cargarCSV();
        ArrayList<DetalleVenta> resultado = new ArrayList<>();
        for (DetalleVenta d : detalles) {
            if (d.getIdVenta() == idVenta) {
                resultado.add(d);
            }
        }
        return resultado;
    }

    public void guardarCSV() {
        PrintWriter writerVentas = null;
        try {
            writerVentas = new PrintWriter(new FileWriter(archivoVentasCsv));
            writerVentas.println("ID,FechaHora,Total,MontoRecibido,Cambio");
            for (Venta v : ventas) {
                writerVentas.println(
                        v.getIdVenta() + "," +
                        v.getFechaHora() + "," +
                        v.getTotal() + "," +
                        v.getMontoRecibido() + "," +
                        v.getCambio()
                );
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (writerVentas != null) {
                writerVentas.close();
            }
        }

        PrintWriter writerDetalles = null;
        try {
            writerDetalles = new PrintWriter(new FileWriter(archivoDetallesCsv));
            writerDetalles.println("ID,IdVenta,IdProducto,NombreProducto,Cantidad,PrecioUnitario,Subtotal");
            for (DetalleVenta d : detalles) {
                writerDetalles.println(
                        d.getIdDetalle() + "," +
                        d.getIdVenta() + "," +
                        d.getIdProducto() + "," +
                        d.getNombreProducto() + "," +
                        d.getCantidad() + "," +
                        d.getPrecioUnitario() + "," +
                        d.getSubtotal()
                );
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (writerDetalles != null) {
                writerDetalles.close();
            }
        }
    }

    public void cargarCSV() {
        File archivoV = new File(archivoVentasCsv);
        if (archivoV.exists()) {
            ventas.clear();
            siguienteIdVenta = 1;
            try (BufferedReader br = new BufferedReader(new FileReader(archivoV))) {
                String linea;
                boolean encabezado = true;
                while ((linea = br.readLine()) != null) {
                    if (encabezado) {
                        encabezado = false;
                        continue;
                    }
                    if (linea.trim().isEmpty()) continue;

                    String[] columnas = linea.split(",");
                    int id = Integer.parseInt(columnas[0]);
                    String fecha = columnas[1];
                    double total = Double.parseDouble(columnas[2]);
                    double montoRecibido = Double.parseDouble(columnas[3]);
                    double cambio = Double.parseDouble(columnas[4]);

                    ventas.add(new Venta(id, fecha, total, montoRecibido, cambio));
                    if (id >= siguienteIdVenta) {
                        siguienteIdVenta = id + 1;
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        File archivoD = new File(archivoDetallesCsv);
        if (archivoD.exists()) {
            detalles.clear();
            siguienteIdDetalle = 1;
            try (BufferedReader br = new BufferedReader(new FileReader(archivoD))) {
                String linea;
                boolean encabezado = true;
                while ((linea = br.readLine()) != null) {
                    if (encabezado) {
                        encabezado = false;
                        continue;
                    }
                    if (linea.trim().isEmpty()) continue;

                    String[] columnas = linea.split(",");
                    int idDetalle = Integer.parseInt(columnas[0]);
                    int idVenta = Integer.parseInt(columnas[1]);
                    int idProducto = Integer.parseInt(columnas[2]);
                    String nombreProducto = columnas[3];
                    int cantidad = Integer.parseInt(columnas[4]);
                    double precioUnitario = Double.parseDouble(columnas[5]);
                    double subtotal = Double.parseDouble(columnas[6]);

                    detalles.add(new DetalleVenta(idDetalle, idVenta, idProducto, nombreProducto,
                            cantidad, precioUnitario, subtotal));
                    if (idDetalle >= siguienteIdDetalle) {
                        siguienteIdDetalle = idDetalle + 1;
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void validarDatos(double total, double montoRecibido, ArrayList<DetalleVenta> carrito) {
        if (carrito == null || carrito.isEmpty()) {
            throw new IllegalArgumentException("Debe agregar productos a la compra");
        }
        if (total <= 0) {
            throw new IllegalArgumentException("El total debe ser mayor a cero");
        }
        if (montoRecibido < total) {
            throw new IllegalArgumentException("El monto recibido es menor al total a pagar");
        }
    }
}