package com.example.comdis_practica_3.server;

import com.example.comdis_practica_3.client.services.ServerService;
import com.example.comdis_practica_3.common.database.DatabaseManager;
import com.example.comdis_practica_3.common.models.User;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;

public class ServerState {
    private static ServerState instance;
    /**
     * TODO: lo que quiero hacer es que cuando se haga el login, se mande tambien la ip y puerto del cliente para poder
     * comunicarse con el y ejecutar sus funciones de rmi ahi.
     */
    HashMap<String,User> connections;
    ArrayList<User> connectedUsers = new ArrayList<>();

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

    public User login(String username, String password) {
        return DatabaseManager.getInstance().loginUser(username, password);
    }
}
