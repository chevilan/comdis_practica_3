package com.example.comdis_practica_3.server;

import com.example.comdis_practica_3.common.interfaces.ServerInterface;
import com.example.comdis_practica_3.common.models.User;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ServerInterfaceImplementation extends UnicastRemoteObject implements ServerInterface {
    ServerState serverState;

    public ServerInterfaceImplementation(ServerState serverState) throws RemoteException {
        super();
        this.serverState = serverState;
    }
    public boolean registerUser(User user) throws RemoteException {
        return serverState.registerUser(user);
    }
    public boolean unregisterUser(String username) throws RemoteException {
        return serverState.unregisterUser(username);
    }
}
