package com.example.comdis_practica_3.common.interfaces;

import com.example.comdis_practica_3.common.models.User;

import java.rmi.*;

public interface ClientsInterface extends Remote {
    public boolean sendMessage(User from, String message) throws RemoteException;
    public boolean sendFriendInvite(User from) throws RemoteException;
    public boolean acceptFriendInvite(User from) throws RemoteException;
    public boolean rejectFriendInvite(User from) throws RemoteException;
    public boolean notifyUserConnected(User from) throws RemoteException;
}
