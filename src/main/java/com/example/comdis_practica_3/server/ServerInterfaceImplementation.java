package com.example.comdis_practica_3.server;

import com.example.comdis_practica_3.common.interfaces.ServerInterface;
import com.example.comdis_practica_3.common.models.User;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ServerInterfaceImplementation extends UnicastRemoteObject implements ServerInterface {

    public ServerInterfaceImplementation(ServerState serverState) throws RemoteException {
        super();
    }
    public boolean registerUser(String username, String password) throws RemoteException {
        return ServerState.getInstance().registerUser(username, password);
    }
    public boolean disconnect(String username) throws RemoteException {
        return ServerState.getInstance().disconnect(username);
    }
    public boolean deleteUser(String username) throws RemoteException {
        return false;
    }
    public User login(String username, String password) throws RemoteException {
        return ServerState.getInstance().login(username, password);
    }
}
