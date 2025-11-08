package com.example.comdis_practica_3.client.controllers;

import com.example.comdis_practica_3.client.services.ServerService;
import com.example.comdis_practica_3.client.services.ClientService;
import com.example.comdis_practica_3.client.controllers.ClientLoginController;
import com.example.comdis_practica_3.common.interfaces.ServerInterface;
import com.example.comdis_practica_3.common.models.User;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ClientRegisterController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private ProgressIndicator progressIndicator;

    @FXML
    private void handleRegister() throws Exception {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (!validateInputs(username, password, confirmPassword)) {
            return;
        }

        progressIndicator.setVisible(true);
        progressIndicator.setProgress(-1.0);

        Task<Boolean> task = ServerService.getInstance().registerUser(username, password);

        task.setOnSucceeded(e -> {
            progressIndicator.setVisible(false);
            if (task.getValue()) {
                showAlert(Alert.AlertType.INFORMATION, "Éxito", "Usuario registrado correctamente", "Puedes iniciar sesión ahora");
                try {
                    goBackToLogin();
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "El usuario ya existe", "Por favor intenta con otro nombre de usuario");
            }
        });

        task.setOnFailed(e -> {
            progressIndicator.setVisible(false);
            showAlert(Alert.AlertType.ERROR, "Error", "Error al registrar", "Ocurrió un error: " + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    private boolean validateInputs(String username, String password, String confirmPassword) {
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Campos vacíos", "Por favor rellena todos los campos", "");
            return false;
        }

        if (username.length() < 3) {
            showAlert(Alert.AlertType.WARNING, "Usuario inválido", "El usuario debe tener al menos 3 caracteres", "");
            return false;
        }

        if (password.length() < 6) {
            showAlert(Alert.AlertType.WARNING, "Contraseña débil", "La contraseña debe tener al menos 6 caracteres", "");
            return false;
        }

        if (!password.equals(confirmPassword)) {
            showAlert(Alert.AlertType.WARNING, "Contraseñas no coinciden", "Las contraseñas no son iguales", "Por favor verifica que ambas sean idénticas");
            return false;
        }

        return true;
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleBack() throws Exception {
        goBackToLogin();
    }

    private void goBackToLogin() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/comdis_practica_3/client-login-view.fxml"));
        Scene scene = new Scene(loader.load(), 600, 500);

        /* enviar hostport al nuevo controlador de login */
        ClientLoginController loginController = loader.getController();
        if (loginController != null) {
            var cs = ClientService.getInstance();
            loginController.setHost(cs.getHost());
            loginController.setPort(cs.getPort());
        }

        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.setScene(scene);
    }

    private void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
