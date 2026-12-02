package com.example.sistemainventarioventas;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class ManejadoresTest {

    @TempDir
    Path tempDir;

    @Test
    void crudProductosYBusqueda() {
        ManejadorCategorias mc = new ManejadorCategorias(tempDir.resolve("categorias.csv").toString());
        ManejadorProductos mp = new ManejadorProductos(mc, tempDir.resolve("productos.csv").toString());

        assertEquals(3, mp.getProductos().size());

        mp.insertar("750004", "Marcador", "Papelería", 15.0, 30);
        assertEquals(4, mp.getProductos().size());

        assertEquals(1, mp.buscarPorNombreOCodigo("750004").size());
        assertEquals(1, mp.buscarPorNombreOCodigo("marc").size());

        Producto marcador = mp.buscarPorCodigo("750004");
        assertNotNull(marcador);
        mp.actualizar(marcador.getIdProducto(), "750004", "Marcador Negro", "Papelería", 18.0, 25);
        assertEquals("Marcador Negro", mp.buscarPorId(marcador.getIdProducto()).getNombre());

        mp.eliminar(marcador.getIdProducto());
        assertEquals(3, mp.getProductos().size());
    }

    @Test
    void registrarCompraYDescontarStock() {
        ManejadorCategorias mc = new ManejadorCategorias(tempDir.resolve("categorias.csv").toString());
        ManejadorProductos mp = new ManejadorProductos(mc, tempDir.resolve("productos.csv").toString());
        ManejadorVentas mv = new ManejadorVentas(
                tempDir.resolve("ventas.csv").toString(),
                tempDir.resolve("detalle_ventas.csv").toString()
        );

        Producto cuaderno = mp.buscarPorCodigo("750001");
        Producto pluma = mp.buscarPorCodigo("750002");
        assertNotNull(cuaderno);
        assertNotNull(pluma);

        ArrayList<DetalleVenta> carrito = new ArrayList<>();
        carrito.add(new DetalleVenta(1, 0, cuaderno.getIdProducto(), cuaderno.getNombre(), 2, cuaderno.getPrecioVenta(), 50.0));
        carrito.add(new DetalleVenta(2, 0, pluma.getIdProducto(), pluma.getNombre(), 3, pluma.getPrecioVenta(), 24.0));

        mp.descontarStock(cuaderno.getIdProducto(), 2);
        mp.descontarStock(pluma.getIdProducto(), 3);
        Venta v = mv.insertarVenta(74.0, 100.0, 26.0, carrito);

        assertEquals(18, mp.buscarPorId(cuaderno.getIdProducto()).getStockActual());
        assertEquals(42, mp.buscarPorId(pluma.getIdProducto()).getStockActual());
        assertEquals(1, mv.getVentas().size());
        assertEquals(2, mv.getDetallesPorVenta(v.getIdVenta()).size());
    }
}