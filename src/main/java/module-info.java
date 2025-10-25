module com.example.comdis_practica_3 {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.ikonli.javafx;
    requires java.rmi;
    requires java.sql;
    requires javafx.graphics;

    opens com.example.comdis_practica_3 to javafx.fxml;
    opens com.example.comdis_practica_3.client to javafx.fxml, javafx.graphics;
    exports com.example.comdis_practica_3;
    opens com.example.comdis_practica_3.client.controllers to javafx.fxml, javafx.graphics;
    opens com.example.comdis_practica_3.client.services to javafx.fxml, javafx.graphics;

    // Exportar e abrir pacotes para RMI
    exports com.example.comdis_practica_3.common.interfaces to java.rmi;
    exports com.example.comdis_practica_3.common.models to java.rmi;
    opens com.example.comdis_practica_3.common.interfaces to java.rmi;
    opens com.example.comdis_practica_3.common.models to java.rmi;
    opens com.example.comdis_practica_3.server to java.rmi;
}