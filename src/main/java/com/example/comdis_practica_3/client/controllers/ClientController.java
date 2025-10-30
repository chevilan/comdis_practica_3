package com.example.comdis_practica_3.client.controllers;

import com.example.comdis_practica_3.client.services.ClientService;
import com.example.comdis_practica_3.client.services.ServerService;
import com.example.comdis_practica_3.common.models.Message;
import com.example.comdis_practica_3.common.models.User;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.util.ArrayList;

public class ClientController {

    @FXML
    private Label welcomeText;

    // Controls from FXML
    @FXML
    private ListView<String> friendsListView;
    @FXML
    private ListView<String> requestsIncomingListView;
    @FXML
    private ListView<String> requestsOutgoingListView;
    @FXML
    private TextField searchFriendField;
    @FXML
    private Label connectedCountLabel;
    @FXML
    private ListView<String> messagesListView;
    @FXML
    private TextField messageTextField;
    @FXML
    private Button sendButton;
    @FXML
    private Label usernameLabel;
    @FXML
    private ListView<String> connectedListView;

    private User user;
    private ArrayList<User> connectedUsers = new ArrayList<>();
    private ArrayList<String> receivedFriendRequests = new ArrayList<>();
    private ArrayList<String> sendedFriendRequests = new ArrayList<>();
    private ArrayList<Message> messages = new ArrayList<>();

    @FXML
    private void initialize(){
        ClientService clientService = ClientService.getInstance();
        clientService.registerController(this);
        clientService.startListener();

        // Wire send button locally in case FXML doesn't set onAction
        if (sendButton != null) {
            sendButton.setOnAction(evt -> onSendButtonClick());
        }
    }

    public void initData(User user) {
        this.user = user;
        if (welcomeText != null && user != null) {
            welcomeText.setText("Welcome, " + user.getUsername() + "!");
        }
        if (usernameLabel != null && user != null) {
            usernameLabel.setText(user.getUsername());
        }
    }

    @FXML
    private void onHelloButtonClick() {
        if (welcomeText != null && user != null) {
            welcomeText.setText("Hello, " + user.getUsername() + "!");
        }
    }

    public void handleWindowClose() {
        if (user != null) {
            System.out.println("Cerrando sesión del usuario: " + user.getUsername());
            disconnect();
        }
    }

    private void disconnect() {
        if (user == null) return;
        Task<Boolean> task = ServerService.getInstance().disconnect(user.getUsername() );
        new Thread(task).start();
    }

    // Simple send handler - pushes a text entry into the messages list view and stores it
    private void onSendButtonClick() {
        if (messageTextField == null) return;
        String text = messageTextField.getText();
        if (text == null) return;
        text = text.trim();
        if (text.isEmpty()) return;

        String display = (user != null ? user.getUsername() : "Yo") + ": " + text;
        if (messagesListView != null) {
            messagesListView.getItems().add(display);
            messagesListView.scrollTo(messagesListView.getItems().size()-1);
        }

        // store message locally
        // If a Message constructor is available, the developer can replace this with a real Message instance
        // messages.add(new Message(...));

        messageTextField.clear();

        // TODO: send message to server via ServerService if needed
    }

    public void addUserConnected(User connected) {
        connectedUsers.add(connected);
        if (connectedListView != null) connectedListView.getItems().add(connected.getUsername());
        updateConnectedCount();
    }
    public void removeUserConnected(User connected) {
        connectedUsers.remove(connected);
        if (connectedListView != null) connectedListView.getItems().remove(connected.getUsername());
        updateConnectedCount();
    }

    private void updateConnectedCount() {
        if (connectedCountLabel != null) {
            connectedCountLabel.setText("En línea: " + connectedUsers.size());
        }
    }

    public void addReceivedFriendRequest(String friendRequest) {
        receivedFriendRequests.add(friendRequest);
        if (requestsIncomingListView != null) requestsIncomingListView.getItems().add(friendRequest);
    }
    public void removeReceivedFriendRequest(String friendRequest) {
        receivedFriendRequests.remove(friendRequest);
        if (requestsIncomingListView != null) requestsIncomingListView.getItems().remove(friendRequest);
    }
    public void addSendedFriendRequest(String friendRequest) {
        sendedFriendRequests.add(friendRequest);
        if (requestsOutgoingListView != null) requestsOutgoingListView.getItems().add(friendRequest);
    }
    public void removeSendedFriendRequest(String friendRequest) {
        sendedFriendRequests.remove(friendRequest);
        if (requestsOutgoingListView != null) requestsOutgoingListView.getItems().remove(friendRequest);
    }

    public void addUserFriend(User user){
        this.user.getFriends().add(user);
        if (friendsListView != null) friendsListView.getItems().add(user.getUsername());
    }

    public void addMessage(Message message){
        this.messages.add(message);
        if (messagesListView != null) messagesListView.getItems().add(message.toString());
    }
}
