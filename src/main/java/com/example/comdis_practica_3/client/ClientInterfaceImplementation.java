package com.example.comdis_practica_3.client;

import com.example.comdis_practica_3.common.interfaces.ClientsInterface;
import com.example.comdis_practica_3.common.models.User;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ClientInterfaceImplementation extends UnicastRemoteObject implements ClientsInterface {

    public ClientInterfaceImplementation() throws RemoteException {
        super();
    }

    public boolean sendMessage(User from, String message) throws RemoteException {
        return true;
    }
    public boolean sendFriendInvite(User from) throws RemoteException{
        return true;
    }
    public boolean acceptFriendInvite(User from) throws RemoteException{
        return true;
    }
    public boolean rejectFriendInvite(User from) throws RemoteException{
        return true;
    }
    public boolean notifyUserConnected(User from) throws RemoteException{
        return true;
    }

}
