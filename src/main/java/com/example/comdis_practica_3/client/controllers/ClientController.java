package com.example.comdis_practica_3.client.controllers;

import com.example.comdis_practica_3.client.services.ServerService;
import com.example.comdis_practica_3.common.interfaces.ServerInterface;
import com.example.comdis_practica_3.common.models.User;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ClientController {

    @FXML
    private Label welcomeText;

    private String username;

    public void initData(String username) {
        this.username = username;
        welcomeText.setText("Welcome, " + username + "!");
    }

    @FXML
    private void onHelloButtonClick() {
        welcomeText.setText("Hello, " + username + "!");
    }

    public void handleWindowClose() {
        System.out.println("Cerrando sesión del usuario: " + username);
        disconnect();
    }

    private void disconnect() {
        Task<Boolean> task = ServerService.getInstance().disconnect(username);
        new Thread(task).start();
    }
}
