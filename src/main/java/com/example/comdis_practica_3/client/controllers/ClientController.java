package com.example.comdis_practica_3.client.controllers;

import com.example.comdis_practica_3.client.services.ServerService;
import com.example.comdis_practica_3.common.interfaces.ServerInterface;
import com.example.comdis_practica_3.common.models.FriendRequest;
import com.example.comdis_practica_3.common.models.Message;
import com.example.comdis_practica_3.common.models.User;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.util.ArrayList;

public class ClientController {

    @FXML
    private Label welcomeText;

    private User user;
    private ArrayList<User> connectedUsers = new ArrayList<>();
    private ArrayList<FriendRequest> friendRequests = new ArrayList<>();
    private ArrayList<Message> messages = new ArrayList<>();



    public void initData(User user) {
        this.user = user;
        welcomeText.setText("Welcome, " + user.getUsername() + "!");
    }

    @FXML
    private void onHelloButtonClick() {
        welcomeText.setText("Hello, " + user.getUsername() + "!");
    }

    public void handleWindowClose() {
        System.out.println("Cerrando sesión del usuario: " + user.getUsername());
        disconnect();
    }

    private void disconnect() {
        Task<Boolean> task = ServerService.getInstance().disconnect(user.getUsername() );
        new Thread(task).start();
    }
}
