package com.example.comdis_practica_3.client.services;


import com.example.comdis_practica_3.client.ClientInterfaceImplementation;
import com.example.comdis_practica_3.client.controllers.ClientController;
import com.example.comdis_practica_3.client.controllers.ClientLoginController;
import com.example.comdis_practica_3.common.models.Message;

import java.rmi.*;
import java.rmi.registry.LocateRegistry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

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

    /**
     * había un problema al recibir funciones (callbacks del servidor), por ejemplo, la notificación de un usuario
     * conectado, cuando el clientController aún no estaba inicializado. entonces, se perdía la llamada, por esto hay
     * que crear unos buffers que se liberen cuando se defina el controller. además también se sincronizan las llamadas
     * con synchronized para que no haya condiciones de carrera
     */

    private final Object lock = new Object();
    private final HashMap<String, String> pendingConnected = new HashMap<>();
    private final List<String> pendingIncomingRequests = new ArrayList<>();
    private final List<String> pendingAccepted = new ArrayList<>();
    private final List<String> pendingRejected = new ArrayList<>();
    private final List<Message> pendingMessages = new ArrayList<>();
    private final List<String> pendingSended = new ArrayList<>();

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
            /* si hay un loginController registrado enviar host port */
            if (this.loginController != null) {
                try {
                    this.loginController.setPort(this.port);
                    this.loginController.setHost(this.host);
                } catch (Exception e) {
                    System.err.println("No se pudo propagar host/port al loginController: " + e.getMessage());
                }
            }
        }, "Client-RMI-Listener").start();
    }

    public boolean notifyUserConnected(String connected, String hostPort) {
        synchronized (lock) {
            if (this.controller == null) {
                pendingConnected.put(connected, hostPort);
                System.out.println("Controller null - queued connected user: " + (connected != null ? connected : "null"));
                return true;
            }
        }
        this.controller.addUserConnected(connected);
        this.controller.getConnections().put(connected, hostPort);
        return true;
    }

    public boolean friendInviteRecived(String sender) {
        synchronized (lock) {
            if (this.controller == null) {
                pendingIncomingRequests.add(sender);
                System.out.println("Controller null - queued incoming request from: " + sender);
                return true;
            }
        }
        this.controller.addReceivedFriendRequest(sender);
        return true;
    }

    public boolean friendInviteAccepted(String accepted, String hostPort) {
        System.out.println("Me han aceptado una solicitud");
        if (accepted == null || accepted.isEmpty()) {
            System.out.println("Usuario recibido es null");
            return false;
        }
        synchronized (lock) {
            if (this.controller == null) {
                pendingAccepted.add(accepted);
                System.out.println("Controller null - queued accepted friend: " + accepted);
                return true;
            }
        }
        this.controller.removeSendedFriendRequest(accepted);
        this.controller.addUserFriend(accepted);
        this.controller.getConnections().put(accepted, hostPort);
        return true;
    }

    public boolean notifyUserDisconnected(String disconnected) {
        if (this.controller == null) {
            return false;
        }
        this.controller.removeUserConnected(disconnected);
        return true;
    }
    public boolean friendInviteRejected(String rejected){
        System.out.println("Me han denegado una solicitud 2");
        if (rejected == null || rejected.isEmpty()) {
            System.out.println("Error recibiendo usuario");
            return false;
        }
        synchronized (lock) {
            if (this.controller == null) {
                pendingRejected.add(rejected);
                System.out.println("Controller null - queued rejected friend: " + rejected);
                return true;
            }
        }
        this.controller.removeSendedFriendRequest(rejected);
        return true;
    }

    public boolean receiveMessage(Message message) throws RemoteException {
        synchronized (lock) {
            if (this.controller == null) {
                pendingMessages.add(message);
                System.out.println("Controller null - queued message");
                return true;
            }
        }
        this.controller.receiveMessage(message);
        return true;
    }

    public void registerController(ClientController controller) {
        this.controller = controller;
        // liberar los buffers
        synchronized (lock) {
            for (var u : pendingConnected.keySet()) {
                this.controller.addUserConnected(u);
                this.controller.getConnections().put(u, pendingConnected.get(u));
            }
            pendingConnected.clear();

            for (String s : pendingIncomingRequests) {
                this.controller.addReceivedFriendRequest(s);
            }
            pendingIncomingRequests.clear();

            for (var a : pendingAccepted) {
                this.controller.removeSendedFriendRequest(a);
                this.controller.addUserFriend(a);
                this.controller.moveTo("Contactos");
            }
            pendingAccepted.clear();

            for (String r : pendingRejected) {
                this.controller.removeReceivedFriendRequest(r);
            }
            pendingRejected.clear();

            for (Message m : pendingMessages) {
                this.controller.receiveMessage(m);
            }
            pendingMessages.clear();

            for (String s : pendingSended) {
                this.controller.addSendedFriendRequest(s);
            }
            pendingSended.clear();
        }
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
        synchronized (lock) {
            if (this.controller == null) {
                pendingSended.add(receiver);
                System.out.println("Controller null - queued sended invite: " + receiver);
                return true;
            }
        }
        controller.addSendedFriendRequest(receiver);
        return true;
    }

}
