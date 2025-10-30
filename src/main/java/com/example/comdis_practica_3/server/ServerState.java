package com.example.comdis_practica_3.server;

import com.example.comdis_practica_3.common.database.DatabaseManager;
import com.example.comdis_practica_3.common.interfaces.ClientsInterface;
import com.example.comdis_practica_3.common.models.User;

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
    // todo ver como hacer para no llamar todo el rato namigng

    public static ServerState getInstance() {
        if (instance == null) {
            instance = new ServerState();
        }
        return instance;
    }

    public boolean registerUser(String username, String password) throws RemoteException {
        return DatabaseManager.getInstance().registerUser(username, password);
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
                try {
                    ClientsInterface client = (ClientsInterface) Naming.lookup(url);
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
        System.out.println("Devolviendo resultado");
        return result;
    }

    public void addConnectedUser(User result, String host, int port) {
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
        ClientsInterface client = getClientInterface(receiver);
        return client.friendInviteReceived(sender);
    }
}
