package com.example.comdis_practica_3.client.controllers;

import com.example.comdis_practica_3.client.services.ClientService;
import com.example.comdis_practica_3.client.services.ServerService;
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

public class ClientLoginController {

    private int port;
    private String host;
    public void setHost(String host) {
        this.host = host;
    }
    public void setPort(int port) {
        this.port = port;
    }

    @FXML
    private void initialize(){
        ClientService clientService = ClientService.getInstance();
        clientService.registerLoginController(this);
        clientService.startListener();
    }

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

        if (!validateCredentials(username, password)) {
            return;
        }

        /* usar el hostport del clientservice */
        var cs = ClientService.getInstance();
        String effectiveHost = cs.getHost();
        int effectivePort = cs.getPort();

        /* si host null usar localhost */
        if (effectiveHost == null) effectiveHost = "localhost";

        /* siu el puerto es 0 esperar a ver si se pone a listenear */
        int waited = 0;
        int waitIntervalMs = 100; // cada 100ms
        int maxWaitMs = 3000; // timeout total 3s
        while (effectivePort == 0 && waited < maxWaitMs) {
            try {
                Thread.sleep(waitIntervalMs);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            }
            waited += waitIntervalMs;
            effectivePort = cs.getPort();
        }

        this.host = effectiveHost;
        this.port = effectivePort;

        if (effectivePort == 0) {
            /* si no hay puerto lanzar error */
            showAlert(Alert.AlertType.ERROR, "Error", "No se pudo iniciar el listener local", "El cliente no ha podido iniciar el servicio RMI local; inténtalo de nuevo.");
            return;
        }

        /* una vez validamos el usuario mostramos indicador */
        progressIndicator.setVisible(true);
        progressIndicator.setProgress(-1.0);
        Task<User> task = ServerService.getInstance().login(username, password, effectiveHost, effectivePort);

        task.setOnSucceeded(e -> {
            progressIndicator.setVisible(false);
            User user = task.getValue();
            if (user != null) {
                try {
                    openMainClient(user);
                } catch (Exception ex) {
                    showAlert(Alert.AlertType.ERROR, "Error", "Error al abrir la aplicación", ex.getMessage());
                }
            } else {
                showAlert(Alert.AlertType.ERROR, "Error de Login", "Usuario o contraseña incorrectos", "Por favor verifica tus credenciales");
            }
        });

        task.setOnFailed(e -> {
            progressIndicator.setVisible(false);
            showAlert(Alert.AlertType.ERROR, "Error", "Error de conexión", "No se pudo conectar al servidor: " + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    private boolean validateCredentials(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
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

        return true;
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.close();
    }

    /* ir a la vista de register */
    @FXML
    private void handleRegisterClick() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/comdis_practica_3/client-register-view.fxml"));
        Scene scene = new Scene(loader.load(), 600, 500);

        var loginController = loader.getController();
        if (loginController instanceof com.example.comdis_practica_3.client.controllers.ClientRegisterController) {
            com.example.comdis_practica_3.client.controllers.ClientRegisterController regCtrl = (com.example.comdis_practica_3.client.controllers.ClientRegisterController) loginController;
            var cs = ClientService.getInstance();
        }

        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.setScene(scene);
    }

    private void openMainClient(User user) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/comdis_practica_3/client-view.fxml"));
        Scene scene = new Scene(loader.load());

        ClientController controller = loader.getController();
        controller.initData(user);

        // registrar el controlador que tiene fxml
        ClientService clientService = ClientService.getInstance();
        clientService.registerController(controller);

        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.setOnCloseRequest(event -> controller.handleWindowClose());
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