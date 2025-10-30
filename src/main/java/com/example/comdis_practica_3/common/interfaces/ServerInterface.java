package com.example.comdis_practica_3.common.interfaces;

import com.example.comdis_practica_3.common.models.User;

import java.rmi.*;

public interface ServerInterface extends Remote {
    public boolean registerUser(String username, String password) throws RemoteException;
    public boolean disconnect(String username) throws RemoteException;
    public boolean deleteUser(String username) throws RemoteException;
    public User login(String username, String password, String host, int port) throws RemoteException;
    //todo: change password, sendFriendInvite, acceptFriendInvite, denyFriendInvite
    public boolean changePassword(String username, String oldPassword, String newPassword) throws RemoteException;
    public boolean sendFriendInvite(String sender, String receiver) throws RemoteException;
    public boolean acceptFriendInvite(String sender, String receiver) throws RemoteException;
    public boolean denyFriendInvite(String sender, String receiver) throws RemoteException;

}
