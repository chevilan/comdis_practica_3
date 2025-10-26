package com.example.comdis_practica_3.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClientLoginApplication extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception{
        FXMLLoader loader = new FXMLLoader(ClientLoginApplication.class.getResource("/com/example/comdis_practica_3/client-login-view.fxml"));
        Scene scene = new Scene(loader.load(), 320, 240);
        stage.setTitle("Iniciar sesión");
        stage.setScene(scene);
        stage.initStyle(javafx.stage.StageStyle.UTILITY);
        stage.show();
    }
}
