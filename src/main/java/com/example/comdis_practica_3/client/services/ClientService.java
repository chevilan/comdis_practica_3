package com.example.comdis_practica_3.client.services;


import com.example.comdis_practica_3.client.ClientInterfaceImplementation;
import com.example.comdis_practica_3.client.controllers.ClientController;
import com.example.comdis_practica_3.client.controllers.ClientLoginController;
import com.example.comdis_practica_3.common.models.Message;
import com.example.comdis_practica_3.common.models.User;

import java.rmi.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * clase de escucha. es necesario poner el cliente a escuchar antes de loggearse, porque para recibir una respuesta hace
 * falta conocer el puerto
 */
public class ClientService {
    private static final ClientService instance = new ClientService();

    private ClientController controller; // controlador de la ui del cliente
    private ClientLoginController loginController;
    private String host = "localhost";
    private int port;
    private int basePort = 3000;
    private int maxPortAttempts = 10;
    private ClientInterfaceImplementation clientInterface;
    private boolean connected = false;

    private ClientService(){}

    public static ClientService getInstance(){
        return instance;
    }

    public void startListener() {
        new Thread(() -> {
            if (connected) {
                return;
            }
            int currentPort = basePort;

            for (int attempt = 0; attempt < maxPortAttempts && !connected; attempt++) {
                try {
                    LocateRegistry.createRegistry(currentPort);
                    System.out.println("→ Registry creado en puerto: " + currentPort);

                    clientInterface = new ClientInterfaceImplementation();
                    String registryURL = "rmi://localhost:" + Integer.toString(currentPort) + "/client";
                    System.out.println("registry URL: " + registryURL);
                    Naming.rebind(registryURL, clientInterface);

                    System.out.println("✓ Cliente registrado correctamente en puerto " + currentPort);
                    connected = true;

                } catch (RemoteException e) {
                    // Puerto ocupado, probar el siguiente
                    System.out.println("✗ Puerto " + currentPort + " no disponible, probando siguiente...");
                    currentPort++;

                } catch (Exception e) {
                    System.err.println("Error inesperado: " + e.getMessage());
                    e.printStackTrace();
                    currentPort++;
                }
            }

            if (!connected) {
                System.err.println("❌ No se pudo iniciar después de " + maxPortAttempts + " intentos");
            }

            this.port = currentPort;
            this.loginController.setPort(this.port);
            this.loginController.setHost(this.host);
        }, "Client-RMI-Listener").start();
    }

    public boolean notifyUserConnected(User connected) {
        if (this.controller == null) {
            System.out.println("Controller aún sin inicializar");
            return false;
        }
        this.controller.addUserConnected(connected);
        return true;
    }

    public boolean friendInviteRecived(String sender) {
        if (this.controller == null) {
            return false;
        }
        this.controller.addReceivedFriendRequest(sender);
        return true;
    }

    public boolean friendInviteAccepted(User accepted) {
        System.out.println("Me han aceptado una solicitud");
        if (this.controller == null) {
            return false;
        }
        if (accepted == null){
            System.out.println("Usuario recibido es null");
            return false;
        }
        this.controller.removeSendedFriendRequest(accepted.getUsername());
        this.controller.addUserFriend(accepted);
        this.controller.moveTo("Contactos");
        return true;
    }

    public boolean notifyUserDisconnected(User disconnected) {
        if (this.controller == null) {
            return false;
        }
        this.controller.removeUserConnected(disconnected);
        return true;
    }

    public boolean friendInviteRejected(String rejected){
        if (this.controller == null) {
            return false;
        }
        this.controller.removeReceivedFriendRequest(rejected);
        return true;
    }

    public boolean addMessage(Message message) throws RemoteException {
        if (this.controller == null) {
            return false;
        }
        this.controller.addMessage(message);
        return true;
    }

    public void registerController(ClientController controller) {
        this.controller = controller;
    }

    public void unregisterController(ClientController controller) {
        if (this.controller == controller) this.controller = null;
    }

    public void registerLoginController(ClientLoginController loginController) {
        this.loginController = loginController;
    }

    public void unregisterLoginController(ClientLoginController loginController) {
        if (this.loginController == loginController) this.loginController = null;
    }

    public int getPort() { return port; }

    public void setPort(int port) { this.port = port; }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public boolean addSendedFriendInvite(String receiver) {
        this.controller.addSendedFriendRequest(receiver);
        return true;
    }

}
