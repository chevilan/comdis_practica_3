package com.example.comdis_practica_3.common.interfaces;

import com.example.comdis_practica_3.common.models.Message;
import com.example.comdis_practica_3.common.models.User;

import java.rmi.*;

public interface ClientsInterface extends Remote {
    boolean sendMessage(Message message) throws RemoteException;
    boolean friendInviteReceived(String sender) throws RemoteException;
    boolean friendInviteAccepted(User accepted) throws RemoteException;
    boolean friendInviteRejected(String rejected) throws RemoteException;
    boolean notifyUserConnected(User connected) throws RemoteException;
    boolean notifyUserDisconnected(User disconnected) throws RemoteException;
    boolean addSendedFriendInvite(String receiver) throws RemoteException;
}
