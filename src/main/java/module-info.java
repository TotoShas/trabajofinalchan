module com.example.sistemainventarioventas {
    requires javafx.controls;
    requires javafx.fxml;

    requires com.dlsc.formsfx;
    requires java.desktop;

    opens com.example.sistemainventarioventas to javafx.fxml;
    exports com.example.sistemainventarioventas;
}