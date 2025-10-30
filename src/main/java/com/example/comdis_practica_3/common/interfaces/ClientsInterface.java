package com.example.comdis_practica_3.common.interfaces;

import com.example.comdis_practica_3.common.models.User;

import java.rmi.*;

public interface ClientsInterface extends Remote {
    public boolean sendMessage(User sender, String message) throws RemoteException;
    public boolean friendInviteReceived(String sender) throws RemoteException;
    public boolean friendInviteAccepted(User accepted) throws RemoteException;
    public boolean friendInviteRejected(User rejected) throws RemoteException;
    public boolean notifyUserConnected(User connected) throws RemoteException;
}
