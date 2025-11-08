package com.example.comdis_practica_3.client.services;

import com.example.comdis_practica_3.common.constants.Constants;
import com.example.comdis_practica_3.common.interfaces.ServerInterface;
import com.example.comdis_practica_3.common.models.User;
import javafx.concurrent.Task;

import java.rmi.Naming;

public class ServerService {
    /* singleton (crazy) */
    private static ServerService instance;
    private ServerInterface server;
    private boolean isConnected = false;

    public static ServerService getInstance() {
        if (instance == null) {
            instance = new ServerService();
        }
        return instance;
    }

    /* Task es una función que se ejecuta en otro hilo en javafx, ServerInterface es lo que devuelve la función run */
    public Task<User> login(String username, String password, String host, int port) {
        return new Task<>() {
            /* esto sería como la función run de runnable */
            @Override
            protected User call() throws Exception {
                System.out.println("Conectando al servidor " + Constants.REGISTRY_URL + "...");
                server = (ServerInterface) Naming.lookup(Constants.REGISTRY_URL);
                System.out.println("Conectado al servidor " + Constants.REGISTRY_URL + "...");
                User user = server.login(username, password, host, port);
                if (user != null) {
                    isConnected = true;
                    System.out.println("Conexión establecida para usuario: " + username);
                }
                return user;
            }
        };
    }

    public Task<Boolean> disconnect(String username) {
        return new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                System.out.println("Desconectando del servidor...");
                if (!isConnected) {
                    return Boolean.FALSE;
                }

                isConnected = Boolean.valueOf(server.disconnect(username));
                return isConnected;
            }
        };
    }

    public Task<Boolean> registerUser(String username, String password) {
        return new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                System.out.println("Registrando nuevo usuario: " + username);
                server = (ServerInterface) Naming.lookup(Constants.REGISTRY_URL);
                boolean result = server.registerUser(username, password);
                System.out.println("Usuario registrado: " + result);
                return result;
            }
        };
    }

    public Task<Boolean> sendFriendInvite(String sender, String receiver) {
        return new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                System.out.println("Enviando invitación de " + sender + " a " + receiver);
                server = (ServerInterface) Naming.lookup(Constants.REGISTRY_URL);
                boolean result = server.sendFriendInvite(sender, receiver);
                System.out.println("Amistad invitada: " + result);
                return result;
            }
        };
    }

    //todo: revisar: sender otro, reciever yo
    public Task<Boolean> acceptFriendInvite(String sender, String receiver) {
        return new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                System.out.println("Aceptando invitación de " + sender + " a " + receiver);
                var result = server.acceptFriendInvite(sender, receiver);
                if (!result){
                    System.out.println("Invitación errónea");
                    return false;
                }
                System.out.println("Invitación aceptada: " + result);
                return true;
            }
        };
    }

    public Task<Boolean> denyFriendInvite(String sender, String receiver) {
        return new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                System.out.println("Rechazando invitación de " + sender + " a " + receiver);
                if (!isConnected) return false;
                boolean result = server.denyFriendInvite(sender, receiver);
                System.out.println("Invitación rechazada: " + result);
                return result;
            }
        };
    }

    public Task<Boolean> changePassword(String username, String oldPassword, String newPassword){
        return new Task<>() {
            /* esto sería como la función run de runnable */
            protected Boolean call() throws Exception {
                if (server==null){
                    System.err.println("No hay conexión con el servidor. No se puede cambiar la contraseña.");
                    return false;
                }

                System.out.println("Solicitando cambio de contraseña para usuario: " + username);
                boolean success = server.changePassword(username, oldPassword, newPassword);

                if (success){
                    System.out.println("Contraseña actualizada correctamente para " + username);
                } else{
                    System.err.println("No se pudo cambiar la contraseña (contraseña actual incorrecta o error en el servidor).");
                }
                return success;
            }
        };
    }

    public Task<Boolean> deleteUser(String username, String password){
        return new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                if (server == null){
                    System.err.println("No hay conexión con el servidor. No se puede eliminar el usuario.");
                    return false;
                }

                System.out.println("Solicitando eliminación de usuario: " + username);
                boolean success = server.deleteUser(username, password);

                if (success){
                    System.out.println("Usuario eliminado correctamente: " + username);
                } else{
                    System.err.println("No se pudo eliminar el usuario (contraseña incorrecta o error en el servidor).");
                }
                return success;
            }
        };
    }

}
