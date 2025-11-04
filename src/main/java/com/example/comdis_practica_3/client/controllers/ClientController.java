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
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import java.rmi.RemoteException;
import java.util.ArrayList;

public class ClientController {

    @FXML
    private Label welcomeText;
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
    @FXML
    private TabPane friendsTabPane;

    private User user;
    private ArrayList<User> connectedUsers = new ArrayList<>();
    private ArrayList<String> receivedFriendRequests = new ArrayList<>();
    private ArrayList<String> sendedFriendRequests = new ArrayList<>();
    private ArrayList<Message> messages = new ArrayList<>();

    public ClientController() {
        System.out.println("[ClientController] ctor -> " + this + " (created)");
    }

    @FXML
    private void initialize(){
        System.out.println("[ClientController] initialize -> " + this);
        System.out.println("  friendsTabPane = " + friendsTabPane);
        System.out.println("  requestsIncomingListView = " + requestsIncomingListView);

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
            welcomeText.setText("Bienvenido, " + user.getUsername() + "!");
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
        Task<User> task = serverService.acceptFriendInvite(senderUsername, user.getUsername());
        task.setOnSucceeded(event -> {
            if (task.getValue() != null) {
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
        Platform.runLater(() -> {
            if (connectedListView != null) connectedListView.getItems().add(connected.getUsername());
            updateConnectedCount();
        });
    }
    public void removeUserConnected(User connected) {
        connectedUsers.remove(connected);
        Platform.runLater(() -> {
            if (connectedListView != null) connectedListView.getItems().remove(connected.getUsername());
            updateConnectedCount();
        });
    }

    private void updateConnectedCount() {
        if (connectedCountLabel != null) {
            connectedCountLabel.setText("En línea: " + connectedUsers.size());
        }
    }

    public void addReceivedFriendRequest(String friendRequest) {
        receivedFriendRequests.add(friendRequest);

        Platform.runLater(() -> {
            if (requestsIncomingListView != null) requestsIncomingListView.getItems().add(friendRequest);

            if (friendsTabPane == null) {
                System.out.println("FriendsTabPane is null");
                return;
            }

            System.out.println("Cambiando tab");
            moveTo("Solicitudes");
        });
    }
    public void moveTo(String destiny){
        Platform.runLater(() -> {
            for (Tab t : friendsTabPane.getTabs()) {
                if (destiny.equals(t.getText())) {
                    friendsTabPane.getSelectionModel().select(t);
                    break;
                }
            }
        });
    }
    public void removeReceivedFriendRequest(String friendRequest) {
        receivedFriendRequests.remove(friendRequest);
        if (requestsIncomingListView != null)
        Platform.runLater(() -> {requestsIncomingListView.getItems().remove(friendRequest);});
    }
    public void addSendedFriendRequest(String friendRequest) {
        sendedFriendRequests.add(friendRequest);
        if (requestsOutgoingListView != null) {
            Platform.runLater(() -> {
                requestsOutgoingListView.getItems().add(friendRequest);
            });
        }
    }
    public void removeSendedFriendRequest(String friendRequest) {
        sendedFriendRequests.remove(friendRequest);
        if (requestsOutgoingListView != null) {
            Platform.runLater(() -> {
                requestsOutgoingListView.getItems().remove(friendRequest);
            });
        }
    }

    public void addUserFriend(User user){
        Platform.runLater(() -> {
            if (this.user == null) {
                System.out.println("addUserFriend: this.user is null - skipping add or buffering needed");
                return;
            }
            if (friendsListView != null) {
                String username = user.getUsername();
                if (!friendsListView.getItems().contains(username)) {
                    friendsListView.getItems().add(username);
                }
            }
            if (this.user.getFriends() != null && !this.user.getFriends().contains(user)) {
                this.user.getFriends().add(user);
            }
        });
    }

    public void addMessage(Message message){
        this.messages.add(message);
        if (messagesListView != null) messagesListView.getItems().add(message.toString());
    }
}
