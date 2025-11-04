package com.example.comdis_practica_3.common.interfaces;

import com.example.comdis_practica_3.common.models.User;

import java.rmi.*;

public interface ServerInterface extends Remote {
    boolean registerUser(String username, String password) throws RemoteException;
    boolean disconnect(String username) throws RemoteException;
    boolean deleteUser(String username) throws RemoteException;
    User login(String username, String password, String host, int port) throws RemoteException;
    //todo: change password, sendFriendInvite, acceptFriendInvite, denyFriendInvite
    boolean changePassword(String username, String oldPassword, String newPassword) throws RemoteException;
    boolean sendFriendInvite(String sender, String receiver) throws RemoteException;
    User acceptFriendInvite(String sender, String receiver) throws RemoteException;
    boolean denyFriendInvite(String sender, String receiver) throws RemoteException;
}
