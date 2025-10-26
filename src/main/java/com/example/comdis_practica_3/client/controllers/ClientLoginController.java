package com.example.comdis_practica_3.client.controllers;

import com.example.comdis_practica_3.client.services.ServerService;
import com.example.comdis_practica_3.common.interfaces.ServerInterface;
import com.example.comdis_practica_3.common.models.User;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ClientLoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private ProgressIndicator progressIndicator;

    @FXML
    private void handleLogin() throws Exception {
        String username = usernameField.getText();
        String password = passwordField.getText();

        validateCredentials(username, password);

        // una vez validamos el usuario mostramos indicador
        progressIndicator.setVisible(true);
        progressIndicator.setProgress(-1.0);
        Task<ServerInterface> task = ServerService.getInstance().connect(new User(username, password));

        task.setOnSucceeded(e -> {
            try {
                openMainClient(username);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });

        new Thread(task).start();
    }

    private boolean validateCredentials(String username, String password) {
        return true;
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.close();
    }

    private void openMainClient(String username) throws Exception {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/comdis_practica_3/client-view.fxml"));
        Scene scene = new Scene(loader.load());

        ClientController controller = loader.getController();
        controller.initData(username);

        Stage stage = (Stage) usernameField.getScene().getWindow();

        // se ejecuta cuando se intenta cerrar la ventana
        stage.setOnCloseRequest(event -> {
            controller.handleWindowClose();
        });

        stage.setScene(scene);
    }
}