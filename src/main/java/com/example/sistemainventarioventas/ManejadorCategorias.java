package com.example.sistemainventarioventas;

import java.io.*;
import java.util.ArrayList;

public class ManejadorCategorias {
    private ArrayList<Categoria> categorias;
    private int siguienteId;
    private final String archivoCsv;

    public ManejadorCategorias() {
        this("categorias.csv");
    }

    public ManejadorCategorias(String archivoCsv) {
        this.archivoCsv = archivoCsv;
        categorias = new ArrayList<>();
        siguienteId = 1;
        cargarCSV();
        if (categorias.isEmpty()) {
            insertar("Papelería");
        }
    }

    public int getSiguienteId() {
        return siguienteId;
    }

    public Categoria insertar(String nombre) {
        validarDatos(nombre);
        Categoria existente = buscarPorNombre(nombre);
        if (existente != null) {
            existente.setActivo(true);
            guardarCSV();
            return existente;
        }
        Categoria nueva = new Categoria(siguienteId, nombre.trim(), true);
        categorias.add(nueva);
        siguienteId++;
        guardarCSV();
        return nueva;
    }

    public ArrayList<Categoria> getCategorias() {
        cargarCSV();
        return categorias;
    }

    public Categoria buscarPorId(int id) {
        cargarCSV();
        for (Categoria categoria : categorias) {
            if (categoria.getIdCategoria() == id) {
                return categoria;
            }
        }
        return null;
    }

    public Categoria buscarPorNombre(String nombre) {
        if (nombre == null) return null;
        cargarCSV();
        for (Categoria categoria : categorias) {
            if (categoria.getNombre().equalsIgnoreCase(nombre.trim())) {
                return categoria;
            }
        }
        return null;
    }

    public boolean estaVacio() {
        cargarCSV();
        return categorias.isEmpty();
    }

    public void guardarCSV() {
        PrintWriter writer = null;
        try {
            writer = new PrintWriter(new FileWriter(archivoCsv));
            writer.println("ID,Nombre,Activo");
            for (Categoria categoria : categorias) {
                writer.println(
                        categoria.getIdCategoria() + "," +
                        categoria.getNombre() + "," +
                        categoria.isActivo()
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

        categorias.clear();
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
                String nombre = columnas[1];
                boolean activo = Boolean.parseBoolean(columnas[2]);

                categorias.add(new Categoria(id, nombre, activo));

                if (id >= siguienteId) {
                    siguienteId = id + 1;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void validarDatos(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("La categoría no puede estar vacía");
        }
    }
}