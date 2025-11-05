package com.example.comdis_practica_3.common.interfaces;

import com.example.comdis_practica_3.common.models.Message;
import com.example.comdis_practica_3.common.models.User;

import java.rmi.*;

public interface ClientInterface extends Remote {
    //todo: no recibir ningún User, solo string username
    boolean sendMessage(Message message) throws RemoteException;
    boolean friendInviteReceived(String sender) throws RemoteException;
    boolean friendInviteAccepted(String accepted, String hostPort) throws RemoteException;
    boolean friendInviteRejected(String rejected) throws RemoteException;
    boolean notifyUserConnected(String connected, String hostPort) throws RemoteException;
    boolean notifyUserDisconnected(String disconnected) throws RemoteException;
    boolean addSendedFriendInvite(String receiver) throws RemoteException;
}
