package com.example.comdis_practica_3.server;

import com.example.comdis_practica_3.common.constants.*;
import com.example.comdis_practica_3.common.interfaces.ServerInterface;

import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.registry.Registry;
import java.rmi.registry.LocateRegistry;
import java.net.*;

public class Server {
    public static void main(String args[]) {
        /* mismo codigo que practica anterior */
        try{
            startRegistry(Constants.SERVER_PORT);
            ServerState serverState = new ServerState();
            ServerInterface serverInterface = new ServerInterfaceImplementation(serverState);
            String registryURL = Constants.REGISTRY_URL;
            Naming.rebind(registryURL, serverInterface);
            System.out.println("Iniciando servidor...");
            listRegistry(registryURL);
            System.out.println("Servidor corriendo " + registryURL);
        }
        catch (Exception re) {
            System.out.println("Exception in server: " + re);
        }
    }

    private static void startRegistry(int port) throws RemoteException {
        try {
            Registry registry = LocateRegistry.getRegistry(port);
            registry.list();
        } catch (RemoteException e) {
            System.out.println("RMI registry cannot be located at port " + port + ": " + e.getMessage());
            final Registry registry = LocateRegistry.createRegistry(port);
            System.out.println("RMI registry created at port " + port);
        }
    }

    private static void listRegistry(String registryURL) throws RemoteException, MalformedURLException {
        String[] names = Naming.list(registryURL);
        for (int i = 0; i < names.length; i++)
            System.out.println(names[i]);
    }
}
