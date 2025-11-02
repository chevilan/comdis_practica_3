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

    public ServerState(){
        updateUsers();
        System.out.println("Iniciando servidor...");
        System.out.println("Usuarios de la aplicación:");
        for (User u: users) {
            System.out.println(u);
        }
    }

    public static ServerState getInstance() {
        if (instance == null) {
            instance = new ServerState();
        }
        return instance;
    }

    public boolean registerUser(String username, String password) throws RemoteException {
        var r = DatabaseManager.getInstance().registerUser(username, password);
        updateUsers();
        return r;
    }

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

    private ClientsInterface getClientInterface(String username) throws RemoteException {
        for (User user : connections.keySet()) {
            if (user.getUsername().equals(username)) {
                String url = "rmi://" + connections.get(user) + "/client";
                System.out.println(url);
                try {
                    ClientsInterface client = (ClientsInterface) Naming.lookup(url);
                    if (client == null) {
                        System.out.println("Me cago en dios");
                    }
                    return client;
                } catch (Exception e) {
                    System.err.println("Error obteniendo interfaz de cliente: " + e.getMessage());
                }
            }
        }
        return null;
    }

    private ClientsInterface getClientInterface(User user) throws RemoteException {
        String url = "rmi://" + connections.get(user) + "/client";
        try {
            ClientsInterface client = (ClientsInterface) Naming.lookup(url);
            return client;
        } catch (Exception e) {
            System.err.println("Error obteniendo interfaz de cliente: " + e.getMessage());
        }
        return null;
    }

    public User login(String username, String password, String host, int port) {
        System.out.println("Connecting database...");
        User result = DatabaseManager.getInstance().loginUser(username, password);
        System.out.println("Database answer: " + ((result != null) ? "true" : "false"));
        // hilo en segundo plano para respuesta rapida y porque esta funcion no esta funcionando
        new Thread(() -> addConnectedUser(result, host, port)).start();
        new Thread(() -> updateFriendInvites(getUserByUsername(username))).start();
        System.out.println("Devolviendo resultado");
        return result;
    }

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
    }

    public void addConnectedUser(User result, String host, int port) {
        System.out.println("Adding connected user...");
        connectedUsers.add(result);
        String name = host + ":" + port;
        connections.put(result, name);
        if (result.getFriends() == null) {
            return;
        }
        for (User user : result.getFriends()) {
            for (User friend : connections.keySet()) {
                if (user.equals(friend)) {
                    // si está conectado alguno de sus amigos notificarlo
                    try {
                        notifyFriend(user, friend);
                    } catch (Exception e) {
                        System.err.println("Error en ServerState: " + e.getMessage());
                    }

                }
            }
        }
    }

    private void notifyFriend(User user, User friend) throws MalformedURLException, NotBoundException, RemoteException {
        ClientsInterface client = getClientInterface(friend);
        client.notifyUserConnected(user);
    }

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
        //System.out.println("Buscando usuario " + username);
        for (User user : connectedUsers) {
            //System.out.println("Comparando " +  user.getUsername() + " con " + username);
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

    private void updateUsers() {
        var dbm = DatabaseManager.getInstance();
        /* cargar todos los users existente */
        users = (ArrayList<User>) dbm.getAllUsers();
    }
}
