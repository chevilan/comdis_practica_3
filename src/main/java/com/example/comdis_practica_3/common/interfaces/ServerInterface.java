package com.example.comdis_practica_3.common.interfaces;

import com.example.comdis_practica_3.common.models.User;

import java.rmi.*;

public interface ServerInterface extends Remote {
    public boolean registerUser(User user) throws RemoteException;
    public boolean unregisterUser(String username) throws RemoteException;
}
