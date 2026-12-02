package com.example.sistemainventarioventas;

import java.io.*;
import java.util.ArrayList;

public class ManejadorProductos {
    private ArrayList<Producto> productos;
    private int siguienteId;
    private final String archivoCsv;
    private final ManejadorCategorias manejadorCategorias;

    public ManejadorProductos(ManejadorCategorias manejadorCategorias) {
        this(manejadorCategorias, "productos.csv");
    }

    public ManejadorProductos(ManejadorCategorias manejadorCategorias, String archivoCsv) {
        this.manejadorCategorias = manejadorCategorias;
        this.archivoCsv = archivoCsv;
        productos = new ArrayList<>();
        siguienteId = 1;
        cargarCSV();

        if (!new File(this.archivoCsv).exists()) {
            insertar("750001", "Cuaderno", "Papelería", 25.00, 20);
            insertar("750002", "Pluma", "Papelería", 8.00, 45);
            insertar("750003", "Carpeta", "Papelería", 18.00, 12);
        }
    }

    public int getSiguienteId() {
        return siguienteId;
    }

    public void insertar(String codigoBarras, String nombre, String categoriaNombre,
                         double precioVenta, int stockActual) {
        validarDatos(codigoBarras, nombre, categoriaNombre, precioVenta, stockActual);

        Categoria cat = manejadorCategorias.insertar(categoriaNombre);
        productos.add(new Producto(
                siguienteId,
                cat.getIdCategoria(),
                codigoBarras.trim(),
                nombre.trim(),
                cat.getNombre(),
                precioVenta,
                stockActual,
                true
        ));
        siguienteId++;
        guardarCSV();
    }

    public ArrayList<Producto> getProductos() {
        cargarCSV();
        ArrayList<Producto> activos = new ArrayList<>();
        for (Producto p : productos) {
            if (p.isActivo()) {
                activos.add(p);
            }
        }
        return activos;
    }

    public ArrayList<Producto> buscarPorNombreOCodigo(String filtro) {
        ArrayList<Producto> activos = getProductos();
        if (filtro == null || filtro.trim().isEmpty()) {
            return activos;
        }

        String texto = filtro.trim().toLowerCase();
        ArrayList<Producto> resultado = new ArrayList<>();
        for (Producto p : activos) {
            if (p.getNombre().toLowerCase().contains(texto) ||
                p.getCodigoBarras().toLowerCase().contains(texto)) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    public void actualizar(int id, String nuevoCodigo, String nuevoNombre, String nuevaCategoria,
                           double nuevoPrecio, int nuevoStock) {
        validarDatos(nuevoCodigo, nuevoNombre, nuevaCategoria, nuevoPrecio, nuevoStock);

        Producto producto = buscarPorId(id);
        if (producto != null) {
            Categoria cat = manejadorCategorias.insertar(nuevaCategoria);
            producto.setIdCategoria(cat.getIdCategoria());
            producto.setCodigoBarras(nuevoCodigo.trim());
            producto.setNombre(nuevoNombre.trim());
            producto.setCategoriaNombre(cat.getNombre());
            producto.setPrecioVenta(nuevoPrecio);
            producto.setStockActual(nuevoStock);
            guardarCSV();
        } else {
            throw new IllegalArgumentException("No existe un producto con el ID " + id);
        }
    }

    public void eliminar(int id) {
        Producto producto = buscarPorId(id);
        if (producto != null) {
            producto.setActivo(false);
            guardarCSV();
        } else {
            throw new IllegalArgumentException("No existe un producto con el ID " + id);
        }
    }

    public void descontarStock(int id, int cantidad) {
        Producto producto = buscarPorId(id);
        if (producto != null && producto.isActivo()) {
            if (producto.getStockActual() < cantidad) {
                throw new IllegalArgumentException("Stock insuficiente para " + producto.getNombre());
            }
            producto.setStockActual(producto.getStockActual() - cantidad);
            guardarCSV();
        } else {
            throw new IllegalArgumentException("No existe un producto con el ID " + id);
        }
    }

    public Producto buscarPorId(int id) {
        cargarCSV();
        for (Producto producto : productos) {
            if (producto.getIdProducto() == id) {
                return producto;
            }
        }
        return null;
    }

    public Producto buscarPorCodigo(String codigoBarras) {
        cargarCSV();
        for (Producto producto : productos) {
            if (producto.isActivo() && producto.getCodigoBarras().equalsIgnoreCase(codigoBarras.trim())) {
                return producto;
            }
        }
        return null;
    }

    public int buscarPosicionId(int id) {
        cargarCSV();
        for (int i = 0; i < productos.size(); i++) {
            if (productos.get(i).getIdProducto() == id) {
                return i;
            }
        }
        return -1;
    }

    public boolean estaVacio() {
        cargarCSV();
        return getProductos().isEmpty();
    }

    public void guardarCSV() {
        PrintWriter writer = null;
        try {
            writer = new PrintWriter(new FileWriter(archivoCsv));
            writer.println("ID,IdCategoria,CodigoBarras,Nombre,Categoria,PrecioVenta,StockActual,Activo");
            for (Producto producto : productos) {
                writer.println(
                        producto.getIdProducto() + "," +
                        producto.getIdCategoria() + "," +
                        producto.getCodigoBarras() + "," +
                        producto.getNombre() + "," +
                        producto.getCategoriaNombre() + "," +
                        producto.getPrecioVenta() + "," +
                        producto.getStockActual() + "," +
                        producto.isActivo()
                );
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    public void cargarCSV() {
        File archivo = new File(archivoCsv);
        if (!archivo.exists()) return;

        productos.clear();
        siguienteId = 1;

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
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
                int idCategoria = Integer.parseInt(columnas[1]);
                String codigoBarras = columnas[2];
                String nombre = columnas[3];
                String categoriaNombre = columnas[4];
                double precioVenta = Double.parseDouble(columnas[5]);
                int stockActual = Integer.parseInt(columnas[6]);
                boolean activo = Boolean.parseBoolean(columnas[7]);

                productos.add(new Producto(id, idCategoria, codigoBarras, nombre, categoriaNombre,
                        precioVenta, stockActual, activo));

                if (id >= siguienteId) {
                    siguienteId = id + 1;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void validarDatos(String codigoBarras, String nombre, String categoriaNombre,
                              double precioVenta, int stockActual) {
        if (codigoBarras == null || codigoBarras.trim().isEmpty()) {
            throw new IllegalArgumentException("El código de barras no puede estar vacío");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        if (categoriaNombre == null || categoriaNombre.trim().isEmpty()) {
            throw new IllegalArgumentException("La categoría no puede estar vacía");
        }
        if (precioVenta <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a cero");
        }
        if (stockActual < 0) {
            throw new IllegalArgumentException("La cantidad inicial no puede ser negativa");
        }
    }
}