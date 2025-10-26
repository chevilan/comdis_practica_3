package com.example.comdis_practica_3.common.interfaces;

import com.example.comdis_practica_3.common.models.User;

import java.rmi.*;

public interface ServerInterface extends Remote {
    public boolean registerUser(String username, String password) throws RemoteException;
    public boolean disconnect(String username) throws RemoteException;
    public boolean deleteUser(String username) throws RemoteException;
    public User login(String username, String password) throws RemoteException;
}
