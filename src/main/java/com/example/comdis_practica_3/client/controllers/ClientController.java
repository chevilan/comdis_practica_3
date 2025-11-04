package com.example.comdis_practica_3.client.controllers;

import com.example.comdis_practica_3.client.services.ClientService;
import com.example.comdis_practica_3.client.services.ServerService;
import com.example.comdis_practica_3.common.models.Message;
import com.example.comdis_practica_3.common.models.User;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import java.rmi.RemoteException;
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

        if (sendButton != null) {
            sendButton.setOnAction(evt -> onSendButtonClick());
        }
        // todo: revisar esto:
        if (requestsIncomingListView != null) {
            requestsIncomingListView.setCellFactory(listView -> new ListCell<String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setGraphic(null);
                        setText(null);
                    } else {
                        HBox container = new HBox(10);
                        container.setAlignment(Pos.CENTER_LEFT);
                        container.setPadding(new Insets(5, 5, 5, 5));

                        Label usernameLabel = new Label(item);
                        usernameLabel.setStyle("-fx-text-fill: #ffffff; -fx-font-weight: 600;");

                        Region spacer = new Region();
                        HBox.setHgrow(spacer, Priority.ALWAYS);

                        Button acceptBtn = new Button("✓");
                        acceptBtn.getStyleClass().add("accept-button");
                        acceptBtn.setOnAction(e -> onAcceptFriendRequest(item));

                        Button declineBtn = new Button("✕");
                        declineBtn.getStyleClass().add("decline-button");
                        declineBtn.setOnAction(e -> onDeclineFriendRequest(item));

                        container.getChildren().addAll(usernameLabel, spacer, acceptBtn, declineBtn);
                        setGraphic(container);
                        setText(null);
                    }
                }
            });
        }

        if (friendsListView != null) {
            friendsListView.setCellFactory(listView -> new ListCell<String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setGraphic(null);
                        setText(null);
                    } else {
                        Label label = new Label("👤 " + item);
                        label.setStyle("-fx-text-fill: #ffffff;");
                        setGraphic(label);
                        setText(null);
                    }
                }
            });
        }

        if (connectedListView != null) {
            connectedListView.setCellFactory(listView -> new ListCell<String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setGraphic(null);
                        setText(null);
                    } else {
                        Label label = new Label("🟢 " + item);
                        label.setStyle("-fx-text-fill: #ffffff;");
                        setGraphic(label);
                        setText(null);
                    }
                }
            });
        }
    }

    public void initData(User user) {
        if (user == null) {
            System.out.println("Received user is null");
            return;
        }
        this.user = user;
        if (welcomeText != null && user != null) {
            welcomeText.setText("Welcome, " + user.getUsername() + "!");
        }
        if (usernameLabel != null && user != null) {
            usernameLabel.setText(user.getUsername());
        }
        updateUserFriends(user);
    }

    private void updateUserFriends(User user) {
        var friends = user.getFriends();

        if (friends == null){
            System.out.println("no hay amigos");
            return;
        }
        System.out.println(friends.size() + " amigos para " + user.getUsername());
        for (var friend : friends) {
            friendsListView.getItems().add(friend.getUsername());
        }
    }

    @FXML
    public void onAddFriendButtonClick(){
        System.out.println("Añadiendo usuario");
        ServerService serverService = ServerService.getInstance();
        Task<Boolean> task = serverService.sendFriendInvite(user.getUsername(), searchFriendField.getText());
        new Thread(task).start();
        System.out.println("Invitación enviada de " + user.getUsername() + " a " + searchFriendField.getText());
        addSendedFriendRequest(searchFriendField.getText());
        searchFriendField.clear();
    }

    private void onAcceptFriendRequest(String senderUsername) {
        System.out.println("Aceptando solicitud de amistad de: " + senderUsername);
        ServerService serverService = ServerService.getInstance();
        Task<Boolean> task = serverService.acceptFriendInvite(senderUsername, user.getUsername());
        task.setOnSucceeded(event -> {
            if (task.getValue()) {
                Platform.runLater(() -> {
                    removeReceivedFriendRequest(senderUsername);
                    System.out.println("Solicitud aceptada correctamente");
                });
            }
        });
        new Thread(task).start();
    }

    private void onDeclineFriendRequest(String senderUsername) {
        System.out.println("Rechazando solicitud de amistad de: " + senderUsername);
        ServerService serverService = ServerService.getInstance();
        Task<Boolean> task = serverService.denyFriendInvite(senderUsername, user.getUsername());
        task.setOnSucceeded(event -> {
            if (task.getValue()) {
                Platform.runLater(() -> {
                    removeReceivedFriendRequest(senderUsername);
                    System.out.println("Solicitud rechazada correctamente");
                });
            }
        });
        new Thread(task).start();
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
        //TODO: enviar mensaje
        messageTextField.clear();
    }

    public void addUserConnected(User connected) {
        if (connectedUsers.contains(connected)) {
            return;
        }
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
