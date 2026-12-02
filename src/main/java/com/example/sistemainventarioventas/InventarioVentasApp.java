package com.example.sistemainventarioventas;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

public class InventarioVentasApp extends Application {

    public static void main(String[] args) {
        Application.launch(args);
    }

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(InventarioVentasApp.class.getResource("inventario-ventas-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 700, 600);
        stage.setTitle("Sistema de Inventario y Ventas");
        stage.centerOnScreen();
        stage.getIcons().add(new Image(getClass().getResourceAsStream("portada java.png")));
        stage.setScene(scene);
        stage.show();
    }
}