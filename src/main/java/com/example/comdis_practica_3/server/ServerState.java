package com.example.comdis_practica_3.server;

import com.example.comdis_practica_3.common.database.DatabaseManager;
import com.example.comdis_practica_3.common.interfaces.ClientsInterface;
import com.example.comdis_practica_3.common.models.FriendRequest;
import com.example.comdis_practica_3.common.models.User;
import javafx.scene.chart.PieChart;

import java.net.MalformedURLException;
import java.rmi.Naming;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;

public class ServerState {
    private static ServerState instance;
    HashMap<User, String> connections = new HashMap<>();
    ArrayList<User> connectedUsers = new ArrayList<>();
    ArrayList<User> users;

    /* actualiza la información del servidor con la base de datos */
    public ServerState(){
        updateUsers();
        System.out.println("Iniciando servidor...");
        System.out.println("Usuarios de la aplicación:");
        for (User u: users) {
            System.out.println(u);
        }
    }
    /* función para obtener la instancia del singleton */
    public static ServerState getInstance() {
        if (instance == null) {
            instance = new ServerState();
        }
        return instance;
    }
    /* registrar un usuario en la base de datos, también actualiza la lista del servidor */
    public boolean registerUser(String username, String password) throws RemoteException {
        var r = DatabaseManager.getInstance().registerUser(username, password);
        updateUsers();
        return r;
    }
    /* desconecta un usuario del servidor, todo: queda notificar usuarios */
    public boolean disconnect(String username) {
        for (User user : connectedUsers) {
            if (user.getUsername().equals(username)) {
                connectedUsers.remove(user);
                System.out.println("User " + user.getUsername() + " has been unregistered!");
                return true;
            }
        }
        return false;
    }
    /* obtiene la interfaz de un cliente para ejecutar sus métodos usando username */
    private ClientsInterface getClientInterface(String username) throws RemoteException {
        var user = getUserByUsername(username);
        return getClientInterface(user);
    }
    /* obtiene la interfaz de un cliente por usuario */
    private ClientsInterface getClientInterface(User user) throws RemoteException {
        System.out.println("Buscando a " + user);
        for (var con : connections.keySet()) {
            System.out.println(con);
        }
        String con = this.connections.get(user);
        String url = "rmi://" + con + "/client";
        try {
            ClientsInterface client = (ClientsInterface) Naming.lookup(url);
            return client;
        } catch (Exception e) {
            System.err.println("Error obteniendo interfaz de cliente: " + e.getMessage());
        }
        return null;
    }
    /* logea un usuario en el servidor (la contraseña se envía y almacena en texto plano porque no hace falta más) */
    public User login(String username, String password, String host, int port) {
        System.out.println("Connecting database...");
        User result = DatabaseManager.getInstance().loginUser(username, password);
        System.out.println("Database answer: " + ((result != null) ? "true" : "false"));
        var conUsers = new Thread(() -> addConnectedUser(result, host, port));
        conUsers.start();
        try {
            conUsers.join(); // hay que esperar porque hace falta que connections tenga los usuarios pa la siguiente fun
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        new Thread(() -> updateFriendInvites(getUserByUsername(username))).start();
        System.out.println("Devolviendo resultado");
        for (var u : users) {
            if (u.getUsername().equals(username)) {
                System.out.println("Returning: " + u);
                return u;
            }
        }
        return result;
    }
    /* actualizar las invitaciones de un usuario (que se acaba de conectar) */
    private void updateFriendInvites(User user) {
        if (user == null) {
            System.out.println("Usuario es null");
            return;
        }
        System.out.println("Updating friend invites...");
        var dbm = DatabaseManager.getInstance();
        var fRequests = (ArrayList<FriendRequest>) dbm.getReceivedFriendRequests(user.getId());
        System.out.println(fRequests.size() + " invitaciones pendientes para " + user.getUsername());
        for (FriendRequest fRequest : fRequests) {
            try {
                notifyFriendInvite(fRequest.getRequesterId(), fRequest.getRecipientId());
            } catch (RemoteException e) {
                System.err.println("Error notifying friend invite: " + e.getMessage());
            }
        }
        var fSendedRequests = (ArrayList<FriendRequest>) dbm.getSentFriendRequests(user.getId());
        System.out.println(fSendedRequests.size() + " invitaciones enviadas pendientes por " + user.getUsername());
        for (FriendRequest fRequest : fSendedRequests) {
            try {
                notifySendedFriendRequest(fRequest.getRequesterId(), fRequest.getRecipientId());
            } catch (RemoteException e) {
                System.err.println("Error notifying friend invite: " + e.getMessage());
            }
        }
    }
    /* añade una conexión a la lista de conexiones y usuarios conectados */
    private void addConnectedUser(User result, String host, int port) {
        System.out.println("Adding connected user...");
        connectedUsers.add(result);
        String name = host + ":" + port;
        connections.put(result, name);
        System.out.println("Notificando usuarios conectados");
        notifyFriendsConnected(result);
    }

    private void notifyFriendsConnected(User user) {
        if (user == null) {
            System.out.println("Usuario es null");
            return;
        }
        var friends = user.getFriends();
        if (friends == null) {
            System.out.println(user.getUsername() + " no tiene amigos?");
            return;
        }
        System.out.println(friends.size() + " amigos conectados para " + user.getUsername());
        for (User u : friends) {
            for (User friend : connections.keySet()) {
                if (friend.equals(u)) {
                    try {
                        notifyFriend(friend, friend);
                    } catch (Exception e) {
                        System.err.println("Error notifying friend invite: " + e.getMessage());
                    }
                }
            }
        }
    }
    /* notifica de la conexión de un amigo fixme: comprobar que funcione */
    private void notifyFriend(User user, User friend) throws RemoteException {
        ClientsInterface client = getClientInterface(friend);
        client.notifyUserConnected(user);
    }
    /* envia una invitación */
    public boolean sendFriendInvite(String sender, String receiver) throws RemoteException {
        // primero sube la request a la bd y después intenta enviar la soli al usuario en si
        var dbm = DatabaseManager.getInstance();
        User userSender = getUserByUsername(sender);
        User userReceiver = getUserByUsername(receiver);
        if (userSender == null || userReceiver == null) {
            return false;
        }
        var senderId = userSender.getId();
        var receiverId = userReceiver.getId();
        if (dbm.friendRequestExists(senderId, receiverId))
            return true;
        var r = dbm.sendFriendRequest(senderId, receiverId);
        ClientsInterface client = getClientInterface(receiver);
        client.friendInviteReceived(sender);
        return r;
    }

    // esta func no actualiza bd
    private void notifyFriendInvite(int idSender, int idReceiver) throws RemoteException {
        var client = getClientInterface(getUserbyId(idReceiver).getUsername());
        client.friendInviteReceived(getUserbyId(idSender).getUsername());
    }

    private void notifySendedFriendRequest(int idSender, int idReceiver) throws RemoteException {
        var client = getClientInterface(getUserbyId(idSender).getUsername());
        if (client == null) {
            return;
        }
        client.addSendedFriendInvite(getUserbyId(idReceiver).getUsername());
    }

    private User getUserbyId(int id) throws RemoteException {
        for (User user : users) {
            if (user == null)
                continue;
            if (user.getId() == id) {
                return user;
            }
        }
        return null;
    }

    private boolean userExists(String username) throws RemoteException {
        for (User user : connectedUsers) {
            if (user.getUsername().equals(username)) {
                return true;
            }
        }
        return false;
    }

    private User getUserByUsername(String username) {
        System.out.println("Buscando usuario " + username);
        for (User user : users) {
            System.out.println("Comparando " +  user.getUsername() + " con " + username);
            if (user.getUsername().equals(username)) {
                System.out.println("Encontrado!");
                return user;
            }
        }
        return null;
    }

    private void updateUsers() {
        var dbm = DatabaseManager.getInstance();
        /* cargar todos los users existente */
        users = (ArrayList<User>) dbm.getAllUsers();
        for (var user : users) {
            var friends = (ArrayList<User>) dbm.getUserFriends(user.getId());
            if (friends == null) {
                System.out.println("BD devuelve null friends");
            }
            System.out.println("Estableciendo " + friends.size() + " amigos para " + user.getUsername());
            user.setFriends(friends);
        }
    }

    public boolean acceptFriendInvite(String sender, String receiver) throws RemoteException {
        var uReceiver = getUserByUsername(receiver);
        var uSender = getUserByUsername(sender);
        if (uReceiver == null ||  uSender == null) {
            System.out.println("Usuario no econtrado");
            return false;
        }
        var dbm = DatabaseManager.getInstance();
        var friendRequests = dbm.getReceivedFriendRequests(uReceiver.getId());
        var friendRequest = getFRFromListUsingUsernames((ArrayList<FriendRequest>) friendRequests, uSender, uReceiver);
        if (friendRequest == null) {
            System.out.println("No se encontro el friend request");
            return false;
        }
        // ya agrega la amistad
        dbm.acceptFriendRequest(friendRequest.getId(), uSender.getId(), uReceiver.getId());
        // notificar usuario
        if (uSender == null);
            System.out.println("Usuario que acepta solicitud es null");

        new Thread(() -> notifyFriendsConnected(uSender)).start();
        new Thread(() -> notifyFriendsConnected(uReceiver)).start();
        new Thread(() -> userAcceptedRequest(uSender)).start();
        return true;
    }

    private void userAcceptedRequest(User uSender) {
        try {
            var client = getClientInterface(uSender);
            if (client == null) {
                System.out.println("Usuario no conectado");
                return;
            }
            client.friendInviteAccepted(uSender);
        } catch (RemoteException e) {
            System.err.println("Error en ServerState: " + e.getMessage());
        }
    }

    private FriendRequest getFRFromListUsingUsernames(ArrayList<FriendRequest> friendRequests, User sender, User receiver) {
        for (var friendRequest : friendRequests) {
            if (friendRequest.getRequesterId() == sender.getId() && friendRequest.getRecipientId() == receiver.getId()) {
                return friendRequest;
            }
        }
        return null;
    }
}
