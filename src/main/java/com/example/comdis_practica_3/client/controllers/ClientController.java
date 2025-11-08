package com.example.comdis_practica_3.client.controllers;

import com.example.comdis_practica_3.client.services.ClientService;
import com.example.comdis_practica_3.client.services.SalientClientService;
import com.example.comdis_practica_3.client.services.ServerService;
import com.example.comdis_practica_3.common.models.Message;
import com.example.comdis_practica_3.common.models.User;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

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
    @FXML
    private Label conversationUser;
    @FXML
    private Label conversationMessage;
    @FXML
    private Label friendsCountLabel;
    @FXML
    private Label pendingRequestsCountLabel;
    @FXML
    private Button logoutButton;

    private User user;
    private ArrayList<String> connectedUsers = new ArrayList<>();
    private HashMap<String, String> connections = new HashMap<>();
    private ArrayList<String> receivedFriendRequests = new ArrayList<>();
    private ArrayList<String> sendedFriendRequests = new ArrayList<>();
    private ArrayList<Message> messages = new ArrayList<>();
    private String selectedUser;
    private ArrayList<String> friends = new ArrayList<>();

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
            friendsListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    onFriendSelected(newVal);
                }
            });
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
            connectedListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    onConnectedFriendSelected(newVal);
                }
            });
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

    private void onFriendSelected(String friend) {
        selectedUser = friend;
        Platform.runLater(() -> {
            conversationUser.setText("Conversación con " + selectedUser);
            connectedListView.getSelectionModel().clearAndSelect(-1);
        });
        loadMessages(friend);
        // todo si es un usuario que no está conectado, mostrar los mensajes, pero no permitir escribir
    }
    private void onConnectedFriendSelected(String friend) {
        selectedUser = friend;
        Platform.runLater(() -> {
            conversationUser.setText("Conversación con " + selectedUser);
            friendsListView.getSelectionModel().clearAndSelect(-1);
        });
        loadMessages(friend);
    }

    private void loadMessages(String user) {
        List<Message> messageList = getMessages(user);
        Platform.runLater(() -> {
            messagesListView.getItems().clear();
            messagesListView.getSelectionModel().clearSelection();
            if (messageList == null || messageList.isEmpty()) {
                conversationMessage.setText("No hay mensajes todavía");
                return;
            }
            messagesListView.getSelectionModel().clearAndSelect(-1);
            for (var m : messageList) {
                if (m.getSource().equals(user)) {
                    messagesListView.getItems().add(user + ": " + m.getMessage());
                } else {
                    messagesListView.getItems().add("tú: " + m.getMessage());
                }
            }
        });
    }

    private List<Message> getMessages(String user) {
        List<Message> result = new ArrayList<>();
        for (var m : messages) {
            if (m.getDestiny().equals(user) || m.getSource().equals(user)) {
                result.add(m);
            }
        }
        result.sort(java.util.Comparator.comparing(Message::getTimestamp));
        return result;
    }

    public void initData(User user) {
        if (user == null ) {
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
            updateFriendsCount();
            return;
        }
        System.out.println(friends.size() + " amigos para " + user.getUsername());
        for (var friend : friends) {
            friendsListView.getItems().add(friend.getUsername());
            this.friends.add(friend.getUsername());
        }
        updateFriendsCount();
    }

    private void updateFriendsCount() {
        Platform.runLater(() -> {
            if (friendsCountLabel != null && friendsListView != null) {
                friendsCountLabel.setText(String.valueOf(friendsListView.getItems().size()));
            }
        });
    }

    private void updatePendingRequestsCount() {
        Platform.runLater(() -> {
            if (pendingRequestsCountLabel != null) {
                pendingRequestsCountLabel.setText(String.valueOf(receivedFriendRequests.size()));
            }
        });
    }

    @FXML
    public void onAddFriendButtonClick(){
        System.out.println("Añadiendo usuario");
        var friend = searchFriendField.getText().trim();
        if (user.getUsername().equals(friend)) {
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Solicitud inválida");
                alert.setHeaderText(null);
                alert.setContentText("No puedes enviarte una solicitud de amistad a ti mismo.");
                alert.initOwner(welcomeText != null ? welcomeText.getScene().getWindow() : null);
                alert.showAndWait();
            });
            return;
        }
        if (this.friends.contains(friend)) {
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Solicitud inválida");
                alert.setHeaderText(null);
                alert.setContentText("Ya eres amigo de " + friend + ".");
                alert.initOwner(welcomeText != null ? welcomeText.getScene().getWindow() : null);
                alert.showAndWait();
            });
            return;
        }
        ServerService serverService = ServerService.getInstance();
        Task<Boolean> task = serverService.sendFriendInvite(user.getUsername(), friend);
        task.setOnSucceeded(event -> {
            Boolean resultado = task.getValue();
            System.out.println("Resultado: " + resultado);

            if (resultado) {
                addSendedFriendRequest(searchFriendField.getText());
                searchFriendField.clear();
                System.out.println("Invitación enviada correctamente");
            } else {
                System.out.println("Error al enviar la invitación");
            }
        });

        task.setOnFailed(event -> {
            System.out.println("Error en el task: " + task.getException());
        });
        new Thread(task).start();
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
                    addUserFriend(senderUsername);
                });
            }
        });
        new Thread(task).start();
    }
    //todo ?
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

    @FXML
    public void onLogoutButtonClick() {
        System.out.println("Cerrando sesión del usuario: " + (user != null ? user.getUsername() : "unknown"));

        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Cerrar sesión");
            alert.setHeaderText("¿Estás seguro de que quieres cerrar sesión?");
            alert.setContentText("Se perderá la conexión con tus amigos.");
            alert.initOwner(welcomeText != null ? welcomeText.getScene().getWindow() : null);

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    disconnect();
                    if (logoutButton != null && logoutButton.getScene() != null) {
                        logoutButton.getScene().getWindow().hide();
                    }
                }
            });
        });
    }

    private void disconnect() {
        if (user == null) return;
        Task<Boolean> task = ServerService.getInstance().disconnect(user.getUsername());
        new Thread(task).start();
    }

    private void onSendButtonClick() {
        if (messageTextField == null) return;
        String text = messageTextField.getText();
        if (text == null) return;
        text = text.trim();
        if (text.isEmpty()) return;

        String display = (user != null ? user.getUsername() : "tú") + ": " + text;
        if (messagesListView != null) {
            messagesListView.getItems().add(display);
            messagesListView.scrollTo(messagesListView.getItems().size()-1);
        }
        if (selectedUser == null || user == null){
            System.out.println("Usuarios null en mensaje");
            return;
        }
        var message = new Message(text, user.getUsername(), selectedUser);
        messages.add(message);
        var scs = SalientClientService.getInstance();
        new Thread(() -> {scs.sendMessage(message, connections.get(selectedUser));}).start();
        messageTextField.clear();
    }

    public void addUserConnected(String connected) {
        if (connectedUsers.contains(connected)) {
            return;
        }
        connectedUsers.add(connected);
        Platform.runLater(() -> {
            if (connectedListView != null) connectedListView.getItems().add(connected);
            updateConnectedCount();
        });
    }
    public void removeUserConnected(String connected) {
        connectedUsers.remove(connected);
        Platform.runLater(() -> {
            if (connectedListView != null) connectedListView.getItems().remove(connected);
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
            updatePendingRequestsCount();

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
        Platform.runLater(() -> {
            requestsIncomingListView.getItems().remove(friendRequest);
            updatePendingRequestsCount();
        });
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

    public void handleLogout() {
        System.out.println("Cerrando sesión...");
        disconnect();
        Platform.runLater(() -> {
            // Limpiar datos del usuario
            this.user = null;
            this.connectedUsers.clear();
            this.connections.clear();
            this.receivedFriendRequests.clear();
            this.sendedFriendRequests.clear();
            this.messages.clear();
            this.selectedUser = null;

            // Limpiar vistas
            if (friendsListView != null) friendsListView.getItems().clear();
            if (connectedListView != null) connectedListView.getItems().clear();
            if (requestsIncomingListView != null) requestsIncomingListView.getItems().clear();
            if (requestsOutgoingListView != null) requestsOutgoingListView.getItems().clear();
            if (messagesListView != null) messagesListView.getItems().clear();

            // Limpiar campos de texto
            if (searchFriendField != null) searchFriendField.clear();
            if (messageTextField != null) messageTextField.clear();

            // Restablecer etiquetas
            if (welcomeText != null) welcomeText.setText("¡Bienvenido!");
            if (usernameLabel != null) usernameLabel.setText("");
            if (connectedCountLabel != null) connectedCountLabel.setText("En línea: 0");
            if (friendsCountLabel != null) friendsCountLabel.setText("Amigos: 0");
            if (pendingRequestsCountLabel != null) pendingRequestsCountLabel.setText("Solicitudes pendientes: 0");

            // Volver a la vista de inicio de sesión o realizar otra acción necesaria
        });
    }

    public void receiveMessage(Message message) {
        if (!messages.contains(message)) {
            this.messages.add(message);
        }
        Platform.runLater(() -> {
            // mostrar alerta
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("New message");
            alert.setHeaderText("Message from " + message.getSource());
            alert.setContentText(message.getMessage());
            alert.initOwner(welcomeText != null ? welcomeText.getScene().getWindow() : null);
            alert.show();

            // si estaba el usuario seleccionado
            if (messagesListView != null) {
                if (selectedUser != null && selectedUser.equals(message.getSource())) {
                    messagesListView.getItems().add(message.getSource() + ": " + message.getMessage());
                    messagesListView.scrollTo(messagesListView.getItems().size() - 1);
                } else {
                    // añadir algo de mensaejes sin leer?
                }
            }
        });
    }

    public void addUserFriend(String user){
        Platform.runLater(() -> {
            if (this.user == null) {
                System.out.println("addUserFriend: this.user is null - skipping add or buffering needed");
                return;
            }
            if (friendsListView != null) {
                String username = user;
                if (!friendsListView.getItems().contains(username)) {
                    friendsListView.getItems().add(username);
                    friends.add(username);
                    updateFriendsCount();
                }
            }
        });
    }

    public void addMessage(Message message){
        this.messages.add(message);
        if (messagesListView != null) messagesListView.getItems().add(message.toString());
    }
    //TODO:
    @FXML
    public void onProfileButtonClick() {
        if (user == null) {
            System.out.println("Error: usuario no disponible para abrir perfil");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/comdis_practica_3/client-profile-view.fxml"));
            Parent root = loader.load();

            ClientProfileController profileController = loader.getController();
            profileController.initData(user);

            /* callback si se borra la cuenta, se pasa una func lambda que se ejecuta cuando se borra la acc */
            profileController.setOnAccountDeleted(() -> {
                Platform.runLater(() -> {
                    handleLogout();
                    if (welcomeText != null && welcomeText.getScene() != null) {
                        welcomeText.getScene().getWindow().hide();
                    }
                });
            });

            Stage profileStage = new Stage();
            profileStage.setTitle("Mi Perfil - " + user.getUsername());
            profileStage.setScene(new Scene(root));
            profileStage.initModality(Modality.APPLICATION_MODAL);
            profileStage.initOwner(welcomeText.getScene().getWindow());
            profileStage.show();

        } catch (IOException e) {
            System.err.println("Error al abrir ventana de perfil: " + e.getMessage());
            e.printStackTrace();
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("No se pudo abrir el perfil");
                alert.setContentText("Ocurrió un error al cargar la ventana de perfil.");
                alert.initOwner(welcomeText.getScene().getWindow());
                alert.showAndWait();
            });
        }
    }

    public HashMap<String, String> getConnections() {
        return connections;
    }

    public void setConnections(HashMap<String, String> connections) {
        this.connections = connections;
    }
}
