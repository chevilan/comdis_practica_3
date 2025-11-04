package com.example.comdis_practica_3.client;

import com.example.comdis_practica_3.client.services.ClientService;
import com.example.comdis_practica_3.common.interfaces.ClientsInterface;
import com.example.comdis_practica_3.common.models.FriendRequest;
import com.example.comdis_practica_3.common.models.Message;
import com.example.comdis_practica_3.common.models.User;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ClientInterfaceImplementation extends UnicastRemoteObject implements ClientsInterface {

    ClientService clientService = ClientService.getInstance();

    public ClientInterfaceImplementation() throws RemoteException {
        super();
    }
    // esta funcion se ejecuta en tu maquina cuando un usuario te envia msg
    public boolean sendMessage(Message message) throws RemoteException{
        return this.clientService.addMessage(message);
    }
    public boolean friendInviteReceived(String sender) throws RemoteException{
        return this.clientService.friendInviteRecived(sender);
    }
    // usuario accepted acepto tu solicitud
    public boolean friendInviteAccepted(User accepted) throws RemoteException{
        return this.clientService.friendInviteAccepted(accepted);
    }
    // usuario rejected denego tu solcitud
    public boolean friendInviteRejected(String rejected) throws RemoteException{
        return friendInviteRejected(rejected);
    }
    public boolean notifyUserConnected(User connected) throws RemoteException{
        System.out.println("Notificación recibida de " + connected.getUsername());
        return this.clientService.notifyUserConnected(connected);
    }
    public boolean addSendedFriendInvite(String receiver) throws RemoteException {
        return this.clientService.addSendedFriendInvite(receiver);
    }

    public boolean notifyUserDisconnected(User disconnected) throws RemoteException{
        return this.clientService.notifyUserDisconnected(disconnected);
    }

}
