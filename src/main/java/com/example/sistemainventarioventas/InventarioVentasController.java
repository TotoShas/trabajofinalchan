package com.example.sistemainventarioventas;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Optional;

public class InventarioVentasController {

    // Paneles de las ventanas
    @FXML private VBox panelMenuPrincipal;
    @FXML private VBox panelAlmacen;
    @FXML private VBox panelProductos;
    @FXML private VBox panelCompras;

    // Gestion de Almacen
    @FXML private TextField buscarText;
    @FXML private TableView<Producto> tablaAlmacen;
    @FXML private TableColumn<Producto, String> columnaAlmCodigo;
    @FXML private TableColumn<Producto, String> columnaAlmNombre;
    @FXML private TableColumn<Producto, String> columnaAlmCategoria;
    @FXML private TableColumn<Producto, Double> columnaAlmPrecio;
    @FXML private TableColumn<Producto, Integer> columnaAlmStock;

    // Gestion de Productos
    @FXML private TextField codigoText;
    @FXML private TextField nombreText;
    @FXML private TextField categoriaText;
    @FXML private TextField precioText;
    @FXML private TextField stockText;

    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, String> columnaProdCodigo;
    @FXML private TableColumn<Producto, String> columnaProdNombre;
    @FXML private TableColumn<Producto, String> columnaProdCategoria;
    @FXML private TableColumn<Producto, Double> columnaProdPrecio;
    @FXML private TableColumn<Producto, Integer> columnaProdStock;

    // Gestion de Compras
    @FXML private ComboBox<Producto> productoCombo;
    @FXML private TextField cantidadText;
    @FXML private TableView<DetalleVenta> tablaCarrito;
    @FXML private TableColumn<DetalleVenta, String> columnaCarProducto;
    @FXML private TableColumn<DetalleVenta, Integer> columnaCarCantidad;
    @FXML private TableColumn<DetalleVenta, Double> columnaCarPrecio;
    @FXML private TableColumn<DetalleVenta, Double> columnaCarSubtotal;
    @FXML private Label totalLabel;
    @FXML private TextField montoRecibidoText;
    @FXML private Label cambioLabel;

    private ManejadorCategorias manejadorCategorias;
    private ManejadorProductos manejadorProductos;
    private ManejadorVentas manejadorVentas;

    private ObservableList<Producto> listaAlmacen;
    private ObservableList<Producto> listaProductos;
    private ObservableList<DetalleVenta> listaCarrito;

    private int idSeleccionado = -1;
    private double totalCompra = 0;

    @FXML
    public void initialize() {
        manejadorCategorias = new ManejadorCategorias();
        manejadorProductos = new ManejadorProductos(manejadorCategorias);
        manejadorVentas = new ManejadorVentas();

        listaCarrito = FXCollections.observableArrayList();

        // Columnas de la tabla Almacen
        columnaAlmCodigo.setCellValueFactory(new PropertyValueFactory<>("codigoBarras"));
        columnaAlmNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        columnaAlmCategoria.setCellValueFactory(new PropertyValueFactory<>("categoriaNombre"));
        columnaAlmPrecio.setCellValueFactory(new PropertyValueFactory<>("precioVenta"));
        columnaAlmStock.setCellValueFactory(new PropertyValueFactory<>("stockActual"));

        // Columnas de la tabla Productos
        columnaProdCodigo.setCellValueFactory(new PropertyValueFactory<>("codigoBarras"));
        columnaProdNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        columnaProdCategoria.setCellValueFactory(new PropertyValueFactory<>("categoriaNombre"));
        columnaProdPrecio.setCellValueFactory(new PropertyValueFactory<>("precioVenta"));
        columnaProdStock.setCellValueFactory(new PropertyValueFactory<>("stockActual"));

        // Columnas de la tabla Compras
        columnaCarProducto.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        columnaCarCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        columnaCarPrecio.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
        columnaCarSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        tablaCarrito.setItems(listaCarrito);

        // Detectar cuando se selecciona un producto
        tablaProductos.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            cargarSeleccionado();
        });

        // Filtrar en tiempo real en almacen
        buscarText.textProperty().addListener((observable, oldValue, newValue) -> {
            filtrarAlmacen(newValue);
        });

        // Cambio automatico al escribir monto recibido
        montoRecibidoText.textProperty().addListener((observable, oldValue, newValue) -> {
            calcularCambio();
        });

        // Navegacion con Enter en formulario de productos
        codigoText.setOnAction(e -> nombreText.requestFocus());
        nombreText.setOnAction(e -> categoriaText.requestFocus());
        categoriaText.setOnAction(e -> precioText.requestFocus());
        precioText.setOnAction(e -> stockText.requestFocus());

        cargarDatos();
        mostrarMenuPrincipal();
    }

    // ==================== NAVEGACION ====================

    @FXML
    private void mostrarMenuPrincipal() {
        panelMenuPrincipal.setVisible(true);
        panelAlmacen.setVisible(false);
        panelProductos.setVisible(false);
        panelCompras.setVisible(false);
    }

    @FXML
    private void mostrarAlmacen() {
        panelMenuPrincipal.setVisible(false);
        panelAlmacen.setVisible(true);
        panelProductos.setVisible(false);
        panelCompras.setVisible(false);
        filtrarAlmacen(buscarText.getText());
    }

    @FXML
    private void mostrarProductos() {
        panelMenuPrincipal.setVisible(false);
        panelAlmacen.setVisible(false);
        panelProductos.setVisible(true);
        panelCompras.setVisible(false);
        cargarDatos();
    }

    @FXML
    private void mostrarCompras() {
        panelMenuPrincipal.setVisible(false);
        panelAlmacen.setVisible(false);
        panelProductos.setVisible(false);
        panelCompras.setVisible(true);
        cargarDatos();
    }

    // ==================== GESTION DE ALMACEN ====================

    private void filtrarAlmacen(String filtro) {
        listaAlmacen = FXCollections.observableArrayList(manejadorProductos.buscarPorNombreOCodigo(filtro));
        tablaAlmacen.setItems(listaAlmacen);
    }

    // ==================== GESTION DE PRODUCTOS ====================

    private void cargarSeleccionado() {
        Producto producto = tablaProductos.getSelectionModel().getSelectedItem();
        if (producto != null) {
            idSeleccionado = producto.getIdProducto();
            codigoText.setText(producto.getCodigoBarras());
            nombreText.setText(producto.getNombre());
            categoriaText.setText(producto.getCategoriaNombre());
            precioText.setText(String.valueOf(producto.getPrecioVenta()));
            stockText.setText(String.valueOf(producto.getStockActual()));
        }
    }

    @FXML
    private void limpiar() {
        idSeleccionado = -1;
        codigoText.setText("");
        nombreText.setText("");
        categoriaText.setText("");
        precioText.setText("");
        stockText.setText("");
        tablaProductos.getSelectionModel().clearSelection();
    }

    @FXML
    private void registrar() {
        try {
            String codigo = codigoText.getText();
            String nombre = nombreText.getText();
            String categoria = categoriaText.getText();

            if (codigo.isEmpty()) {
                mostrarAlerta("Debe ingresar un código de barras", "Error", Alert.AlertType.ERROR);
                codigoText.requestFocus();
                return;
            } else if (nombre.isEmpty()) {
                mostrarAlerta("Debe ingresar un nombre", "Error", Alert.AlertType.ERROR);
                nombreText.requestFocus();
                return;
            } else if (categoria.isEmpty()) {
                mostrarAlerta("Debe ingresar una categoría", "Error", Alert.AlertType.ERROR);
                categoriaText.requestFocus();
                return;
            }

            double precio = Double.parseDouble(precioText.getText());
            int stock = Integer.parseInt(stockText.getText());

            manejadorProductos.insertar(codigo, nombre, categoria, precio, stock);
            cargarDatos();
            mostrarAlerta("Producto registrado correctamente", "Operacion exitosa", Alert.AlertType.INFORMATION);
        } catch (NumberFormatException e) {
            mostrarAlerta("Precio y cantidad inicial deben ser valores numéricos", "Dato no valido", Alert.AlertType.ERROR);
        } catch (IllegalArgumentException e) {
            mostrarAlerta(e.getMessage(), "Dato no valido", Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void actualizar() {
        try {
            if (idSeleccionado == -1) {
                mostrarAlerta("Debe seleccionar un producto de la tabla", "Error", Alert.AlertType.WARNING);
                return;
            }

            String codigo = codigoText.getText();
            String nombre = nombreText.getText();
            String categoria = categoriaText.getText();

            if (codigo.isEmpty()) {
                mostrarAlerta("Debe ingresar un código de barras", "Error", Alert.AlertType.ERROR);
                codigoText.requestFocus();
                return;
            } else if (nombre.isEmpty()) {
                mostrarAlerta("Debe ingresar un nombre", "Error", Alert.AlertType.ERROR);
                nombreText.requestFocus();
                return;
            } else if (categoria.isEmpty()) {
                mostrarAlerta("Debe ingresar una categoría", "Error", Alert.AlertType.ERROR);
                categoriaText.requestFocus();
                return;
            }

            double precio = Double.parseDouble(precioText.getText());
            int stock = Integer.parseInt(stockText.getText());

            manejadorProductos.actualizar(idSeleccionado, codigo, nombre, categoria, precio, stock);
            cargarDatos();
            mostrarAlerta("Producto actualizado correctamente", "Operacion exitosa", Alert.AlertType.INFORMATION);
        } catch (NumberFormatException e) {
            mostrarAlerta("Precio y cantidad deben ser valores numéricos", "Dato no valido", Alert.AlertType.ERROR);
        } catch (IllegalArgumentException e) {
            mostrarAlerta(e.getMessage(), "Dato no valido", Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void darDeBaja() {
        try {
            if (idSeleccionado == -1) {
                mostrarAlerta("Debe seleccionar un producto de la tabla", "Error", Alert.AlertType.WARNING);
                return;
            }
            if (confirmar("Esta seguro de dar de baja el producto seleccionado?", "Confirmar Operacion")) {
                manejadorProductos.eliminar(idSeleccionado);
                cargarDatos();
                mostrarAlerta("Producto dado de baja correctamente", "Operacion exitosa", Alert.AlertType.INFORMATION);
            }
        } catch (IllegalArgumentException e) {
            mostrarAlerta(e.getMessage(), "Dato no valido", Alert.AlertType.WARNING);
        }
    }

    // ==================== GESTION DE COMPRAS ====================

    @FXML
    private void agregarProducto() {
        Producto seleccionado = productoCombo.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Debe seleccionar un producto", "Error", Alert.AlertType.WARNING);
            return;
        }

        try {
            int cantidad = Integer.parseInt(cantidadText.getText());
            if (cantidad <= 0) {
                mostrarAlerta("La cantidad debe ser mayor a cero", "Dato no valido", Alert.AlertType.ERROR);
                return;
            }
            if (cantidad > seleccionado.getStockActual()) {
                mostrarAlerta("Stock insuficiente. Disponible: " + seleccionado.getStockActual(), "Stock insuficiente", Alert.AlertType.WARNING);
                return;
            }

            double subtotal = cantidad * seleccionado.getPrecioVenta();
            DetalleVenta detalle = new DetalleVenta(
                    listaCarrito.size() + 1,
                    0,
                    seleccionado.getIdProducto(),
                    seleccionado.getNombre(),
                    cantidad,
                    seleccionado.getPrecioVenta(),
                    subtotal
            );
            listaCarrito.add(detalle);
            cantidadText.setText("1");
            calcularTotal();
        } catch (NumberFormatException e) {
            mostrarAlerta("La cantidad debe ser un valor numérico", "Dato no valido", Alert.AlertType.ERROR);
            cantidadText.requestFocus();
        }
    }

    @FXML
    private void quitarProducto() {
        DetalleVenta seleccionado = tablaCarrito.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            listaCarrito.remove(seleccionado);
            calcularTotal();
        }
    }

    @FXML
    private void confirmarCompra() {
        if (listaCarrito.isEmpty()) {
            mostrarAlerta("Debe agregar productos a la compra", "Error", Alert.AlertType.WARNING);
            return;
        }

        try {
            double montoRecibido = Double.parseDouble(montoRecibidoText.getText());
            if (montoRecibido < totalCompra) {
                mostrarAlerta("El monto recibido es menor al total a pagar", "Error", Alert.AlertType.WARNING);
                montoRecibidoText.requestFocus();
                return;
            }

            double cambio = montoRecibido - totalCompra;

            for (DetalleVenta d : listaCarrito) {
                manejadorProductos.descontarStock(d.getIdProducto(), d.getCantidad());
            }

            ArrayList<DetalleVenta> items = new ArrayList<>(listaCarrito);
            manejadorVentas.insertarVenta(totalCompra, montoRecibido, cambio, items);

            listaCarrito.clear();
            montoRecibidoText.setText("");
            calcularTotal();
            cargarDatos();

            mostrarAlerta(String.format("Compra confirmada correctamente\nCambio: $%.2f", cambio),
                    "Operacion exitosa", Alert.AlertType.INFORMATION);
        } catch (NumberFormatException e) {
            mostrarAlerta("El monto recibido debe ser un valor numérico", "Dato no valido", Alert.AlertType.ERROR);
            montoRecibidoText.requestFocus();
        } catch (IllegalArgumentException e) {
            mostrarAlerta(e.getMessage(), "Dato no valido", Alert.AlertType.WARNING);
        }
    }

    private void calcularTotal() {
        totalCompra = 0;
        for (DetalleVenta d : listaCarrito) {
            totalCompra = totalCompra + d.getSubtotal();
        }
        totalLabel.setText(String.format("Total: $%.2f", totalCompra));
        calcularCambio();
    }

    private void calcularCambio() {
        try {
            if (montoRecibidoText.getText().isEmpty()) {
                cambioLabel.setText("Cambio: $0.00");
                return;
            }
            double monto = Double.parseDouble(montoRecibidoText.getText());
            double cambio = monto - totalCompra;
            if (cambio < 0) {
                cambioLabel.setText("Cambio: $0.00");
            } else {
                cambioLabel.setText(String.format("Cambio: $%.2f", cambio));
            }
        } catch (NumberFormatException e) {
            cambioLabel.setText("Cambio: $0.00");
        }
    }

    // ==================== CARGA DE DATOS Y ALERTAS ====================

    private void cargarDatos() {
        listaProductos = FXCollections.observableArrayList(manejadorProductos.getProductos());
        tablaProductos.setItems(listaProductos);

        listaAlmacen = FXCollections.observableArrayList(manejadorProductos.buscarPorNombreOCodigo(buscarText.getText()));
        tablaAlmacen.setItems(listaAlmacen);

        ObservableList<Producto> disponibles = FXCollections.observableArrayList();
        for (Producto p : manejadorProductos.getProductos()) {
            if (p.getStockActual() > 0) {
                disponibles.add(p);
            }
        }
        productoCombo.setItems(disponibles);

        limpiar();
    }

    private void mostrarAlerta(String mensaje, String titulo, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        Stage stage = (Stage) panelMenuPrincipal.getScene().getWindow();
        if (stage != null) {
            alerta.initOwner(stage);
        }
        alerta.showAndWait();
    }

    private boolean confirmar(String mensaje, String titulo) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        Stage stage = (Stage) panelMenuPrincipal.getScene().getWindow();
        if (stage != null) {
            alerta.initOwner(stage);
        }
        Optional<ButtonType> resultado = alerta.showAndWait();

        return resultado.isPresent() && resultado.get() == ButtonType.OK;
    }
}