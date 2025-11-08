package com.example.comdis_practica_3.server;

import com.example.comdis_practica_3.common.database.DatabaseManager;
import com.example.comdis_practica_3.common.interfaces.ServerInterface;
import com.example.comdis_practica_3.common.models.User;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ServerInterfaceImplementation extends UnicastRemoteObject implements ServerInterface {

    public ServerInterfaceImplementation() throws RemoteException {
        super();
    }
    public boolean registerUser(String username, String password) throws RemoteException {
        return ServerState.getInstance().registerUser(username, password);
    }
    public boolean disconnect(String username) throws RemoteException {
        return ServerState.getInstance().disconnect(username);
    }
    public boolean deleteUser(String username, String password) throws RemoteException {
        return ServerState.getInstance().deleteUser(username, password);
    }
    public User login(String username, String password, String host, int port) throws RemoteException {
        System.out.println("User " +  username + " trying to log in.");
        return ServerState.getInstance().login(username, password, host, port);
    }

    public boolean changePassword(String username, String oldPassword, String newPassword) throws RemoteException {
        DatabaseManager db = DatabaseManager.getInstance();

        if (!db.verifyUserPassword(username, oldPassword)) {
            System.out.println("✗ Contraseña incorrecta para usuario: " + username);
            return false;
        }

        return db.updateUserPassword(username, newPassword);
    }

    public boolean sendFriendInvite(String sender, String receiver) throws RemoteException{
        return ServerState.getInstance().sendFriendInvite(sender, receiver);
    }
    public boolean acceptFriendInvite(String sender, String receiver) throws RemoteException{
        return ServerState.getInstance().acceptFriendInvite(sender, receiver);
    }
    public boolean denyFriendInvite(String sender, String receiver) throws RemoteException{
        return ServerState.getInstance().denyFriendInvite(sender, receiver);
    }
}
