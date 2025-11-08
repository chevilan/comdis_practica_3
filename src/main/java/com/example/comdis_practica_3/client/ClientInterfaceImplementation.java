package com.example.comdis_practica_3.client;

import com.example.comdis_practica_3.client.services.ClientService;
import com.example.comdis_practica_3.common.interfaces.ClientInterface;
import com.example.comdis_practica_3.common.models.Message;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ClientInterfaceImplementation extends UnicastRemoteObject implements ClientInterface {

    ClientService clientService = ClientService.getInstance();

    public ClientInterfaceImplementation() throws RemoteException {
        super();
    }
    // esta funcion se ejecuta en tu maquina cuando un usuario te envia msg
    public boolean sendMessage(Message message) throws RemoteException{
        return this.clientService.receiveMessage(message);
    }
    public boolean friendInviteReceived(String sender) throws RemoteException{
        return this.clientService.friendInviteRecived(sender);
    }
    // usuario accepted acepto tu solicitud
    public boolean friendInviteAccepted(String accepted, String hostPort) throws RemoteException{
        return this.clientService.friendInviteAccepted(accepted, hostPort);
    }
    // usuario rejected denego tu solcitud
    public boolean friendInviteRejected(String rejected) throws RemoteException{
        System.out.println("Me han denegado una solicitud");
        return this.clientService.friendInviteRejected(rejected);
    }
    public boolean notifyUserConnected(String connected, String hostPort) throws RemoteException{
        System.out.println("Notificación recibida de " + connected);
        return this.clientService.notifyUserConnected(connected, hostPort);
    }
    public boolean addSendedFriendInvite(String receiver) throws RemoteException {
        return this.clientService.addSendedFriendInvite(receiver);
    }

    public boolean notifyUserDisconnected(String disconnected) throws RemoteException{
        return this.clientService.notifyUserDisconnected(disconnected);
    }

}
