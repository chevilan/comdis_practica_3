package com.example.comdis_practica_3.client.controllers;

import com.example.comdis_practica_3.client.services.ServerService;
import com.example.comdis_practica_3.common.models.User;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.text.SimpleDateFormat;

public class ClientProfileController {

    @FXML
    private Label usernameLabel;
    @FXML
    private Label registrationDateLabel;
    @FXML
    private PasswordField currentPasswordField;
    @FXML
    private PasswordField newPasswordField;
    @FXML
    private PasswordField confirmPasswordField;
    @FXML
    private Button changePasswordButton;
    @FXML
    private Button deleteAccountButton;
    @FXML
    private Button closeButton;

    private User user;
    private Runnable onAccountDeleted;

    public void initData(User user) {
        this.user = user;
        if (user != null) {
            usernameLabel.setText(user.getUsername());

            if (user.getRegistrationDate() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                registrationDateLabel.setText("Miembro desde: " + sdf.format(user.getRegistrationDate()));
            }
        }
    }

    public void setOnAccountDeleted(Runnable callback) {
        this.onAccountDeleted = callback;
    }

    @FXML
    private void onChangePasswordClick() {
        if (user == null) {
            showAlert(Alert.AlertType.ERROR, "Error", "No se pudo obtener la información del usuario.");
            return;
        }

        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        /* checks */
        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Campos incompletos",
                     "Por favor, completa todos los campos de contraseña.");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            showAlert(Alert.AlertType.WARNING, "Contraseñas no coinciden",
                     "La nueva contraseña y la confirmación no coinciden.");
            return;
        }

        if (newPassword.length() < 4) {
            showAlert(Alert.AlertType.WARNING, "Contraseña débil",
                     "La nueva contraseña debe tener al menos 4 caracteres.");
            return;
        }

        if (currentPassword.equals(newPassword)) {
            showAlert(Alert.AlertType.WARNING, "Contraseña igual",
                     "La nueva contraseña no puede ser igual a la actual.");
            return;
        }

        /* deshabilitar botorn */
        changePasswordButton.setDisable(true);

        /* callear servicio */
        ServerService serverService = ServerService.getInstance();
        Task<Boolean> task = serverService.changePassword(user.getUsername(), currentPassword, newPassword);

        task.setOnSucceeded(event -> {
            Boolean success = task.getValue();
            Platform.runLater(() -> {
                changePasswordButton.setDisable(false);

                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "Éxito",
                             "Contraseña actualizada correctamente.");

                    /* clean campos */
                    currentPasswordField.clear();
                    newPasswordField.clear();
                    confirmPasswordField.clear();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error",
                             "No se pudo cambiar la contraseña. Verifica que la contraseña actual sea correcta.");
                }
            });
        });

        task.setOnFailed(event -> {
            Platform.runLater(() -> {
                changePasswordButton.setDisable(false);
                showAlert(Alert.AlertType.ERROR, "Error de conexión",
                         "No se pudo conectar con el servidor. Intenta nuevamente.");
            });
        });

        new Thread(task).start();
    }

    @FXML
    private void onDeleteAccountClick() {
        if (user == null) {
            showAlert(Alert.AlertType.ERROR, "Error", "No se pudo obtener la información del usuario.");
            return;
        }

        /* dialogo para confirmar y eliminar cuent */
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirmar eliminación");
        confirmAlert.setHeaderText("¿Estás seguro de que quieres eliminar tu cuenta?");
        confirmAlert.setContentText("Esta acción es irreversible. Se eliminarán todos tus datos, amistades y mensajes.");

        ButtonType buttonTypeYes = new ButtonType("Sí, eliminar", ButtonBar.ButtonData.OK_DONE);
        ButtonType buttonTypeCancel = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmAlert.getButtonTypes().setAll(buttonTypeYes, buttonTypeCancel);

        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == buttonTypeYes) {
                /* meter contraseña para confirmar */
                TextInputDialog passwordDialog = new TextInputDialog();
                passwordDialog.setTitle("Confirmar con contraseña");
                passwordDialog.setHeaderText("Ingresa tu contraseña para confirmar la eliminación");
                passwordDialog.setContentText("Contraseña:");

                passwordDialog.getEditor().setPromptText("Contraseña");

                passwordDialog.showAndWait().ifPresent(password -> {
                    if (password.isEmpty()) {
                        showAlert(Alert.AlertType.WARNING, "Contraseña requerida",
                                 "Debes ingresar tu contraseña para eliminar la cuenta.");
                        return;
                    }

                    deleteAccountButton.setDisable(true);

                    /* callear servicio */
                    ServerService serverService = ServerService.getInstance();
                    Task<Boolean> task = serverService.deleteUser(user.getUsername(), password);

                    task.setOnSucceeded(event -> {
                        Boolean success = task.getValue();
                        Platform.runLater(() -> {
                            deleteAccountButton.setDisable(false);

                            if (success) {
                                showAlert(Alert.AlertType.INFORMATION, "Cuenta eliminada",
                                         "Tu cuenta ha sido eliminada correctamente.");
                                if (onAccountDeleted != null) {
                                    onAccountDeleted.run();
                                }

                                closeWindow();
                            } else {
                                showAlert(Alert.AlertType.ERROR, "Error",
                                         "No se pudo eliminar la cuenta. Verifica tu contraseña.");
                            }
                        });
                    });

                    task.setOnFailed(event -> {
                        Platform.runLater(() -> {
                            deleteAccountButton.setDisable(false);
                            showAlert(Alert.AlertType.ERROR, "Error de conexión",
                                     "No se pudo conectar con el servidor. Intenta nuevamente.");
                        });
                    });

                    new Thread(task).start();
                });
            }
        });
    }

    @FXML
    private void onCloseClick() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.initOwner(closeButton.getScene().getWindow());
        alert.showAndWait();
    }
}

