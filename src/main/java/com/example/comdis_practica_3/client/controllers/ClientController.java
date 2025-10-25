package com.example.comdis_practica_3.client.controllers;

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
}
