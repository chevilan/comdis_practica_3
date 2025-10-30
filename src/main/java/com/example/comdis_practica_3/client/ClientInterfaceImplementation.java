package com.example.comdis_practica_3.client;

import com.example.comdis_practica_3.common.interfaces.ClientsInterface;
import com.example.comdis_practica_3.common.models.FriendRequest;
import com.example.comdis_practica_3.common.models.User;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ClientInterfaceImplementation extends UnicastRemoteObject implements ClientsInterface {

    public ClientInterfaceImplementation() throws RemoteException {
        super();
    }

    public boolean sendMessage(User sender, String message) throws RemoteException{
        return true; //TODO
    }
    public boolean friendInviteReceived(String sender) throws RemoteException{
        return true; //TODO
    }
    public boolean friendInviteAccepted(User accepted) throws RemoteException{
        return true; //TODO
    }
    public boolean friendInviteRejected(User rejected) throws RemoteException{
        return true; //TODO
    }
    public boolean notifyUserConnected(User connected) throws RemoteException{
        return true; //TODO
    }

}
