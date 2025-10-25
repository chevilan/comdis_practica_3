module com.example.comdis_practica_3 {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.ikonli.javafx;
    requires java.rmi;
    requires java.sql;

    opens com.example.comdis_practica_3 to javafx.fxml;
    exports com.example.comdis_practica_3;
}