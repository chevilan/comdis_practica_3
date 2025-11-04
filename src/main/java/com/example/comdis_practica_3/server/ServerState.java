package com.example.comdis_practica_3.server;

import com.example.comdis_practica_3.common.database.DatabaseManager;
import com.example.comdis_practica_3.common.interfaces.ClientsInterface;
import com.example.comdis_practica_3.common.models.FriendRequest;
import com.example.comdis_practica_3.common.models.User;

import java.rmi.Naming;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

public class ServerState {

    private static ServerState instance;
    /* mapa de usuarios conectados a sus direcciones rmi */
    private HashMap<User, String> connections = new HashMap<>();
    /* lista de usuarios actualmente conectados */
    private ArrayList<User> connectedUsers = new ArrayList<>();
    /* lista completa de usuarios del sistema */
    private ArrayList<User> users;

    /* actualiza la información del servidor con la base de datos */
    public ServerState() {
        updateUsers();
        System.out.println("Iniciando servidor...");
        System.out.println("Usuarios de la aplicación:");
        for (User u : users) {
            System.out.println(u);
        }
    }

    /* función para obtener la instancia del singleton */
 /* todo: revisar: singleton no thread-safe, pero para este proyecto es suficiente */
    public static ServerState getInstance() {
        if (instance == null) {
            instance = new ServerState();
        }
        return instance;
    }

    // ==================== GESTIÓN DE USUARIOS ====================

    /* registrar un usuario en la base de datos, también actualiza la lista del servidor */
    public boolean registerUser(String username, String password) throws RemoteException {
        boolean r = DatabaseManager.getInstance().registerUser(username, password);
        updateUsers();
        return r;
    }

    /* logea un usuario en el servidor (la contraseña se envía y almacena en texto plano porque no hace falta más) */
    public User login(String username, String password, String host, int port) {
        System.out.println("Connecting database...");
        User result = DatabaseManager.getInstance().loginUser(username, password);
        System.out.println("Database answer: " + ((result != null) ? "true" : "false"));

        if (result == null) {
            return null;
        }

        /* todo: revisar: esperamos a que se agregue el usuario antes de continuar */
        Thread conUsers = new Thread(() -> addConnectedUser(result, host, port));
        conUsers.start();
        try {
            conUsers.join(); // hay que esperar porque hace falta que connections tenga los usuarios pa la siguiente fun
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        /* actualizar invitaciones en segundo plano */
        new Thread(() -> updateFriendInvites(getUserByUsername(username))).start();

        /* todo: revisar: devolvemos el usuario actualizado de la lista local en vez del resultado de la bd */
        System.out.println("Devolviendo resultado");
        User updatedUser = getUserByUsername(username);
        if (updatedUser != null) {
            System.out.println("Returning: " + updatedUser);
            return updatedUser;
        }
        return result;
    }

    /* desconecta un usuario del servidor */
 /* todo: revisar: ahora notifica a los amigos cuando un usuario se desconecta */
    public boolean disconnect(String username) {
        User userToDisconnect = null;

        /* todo: revisar: usamos iterator para evitar ConcurrentModificationException */
        Iterator<User> iterator = connectedUsers.iterator();
        while (iterator.hasNext()) {
            User user = iterator.next();
            if (user.getUsername().equals(username)) {
                userToDisconnect = user;
                iterator.remove();
                connections.remove(user);
                System.out.println("User " + user.getUsername() + " has been unregistered!");
                break;
            }
        }

        /* notificar a los amigos que el usuario se desconectó */
        if (userToDisconnect != null) {
            notifyFriendsDisconnected(userToDisconnect);
            return true;
        }
        return false;
    }

    // ==================== BÚSQUEDA DE USUARIOS ====================

    /* obtiene un usuario por su username */
    private User getUserByUsername(String username) {
        if (username == null) {
            return null;
        }
        System.out.println("Buscando usuario " + username);
        if (users == null) {
            return null;
        }
        for (User user : users) {
            if (user != null && user.getUsername() != null) {
                System.out.println("Comparando " + user.getUsername() + " con " + username);
                if (user.getUsername().equals(username)) {
                    System.out.println("Encontrado!");
                    return user;
                }
            }
        }
        return null;
    }

    /* obtiene un usuario por su id */
 /* todo: revisar: corregido nombre de método (getUserbyId -> getUserById) */
    private User getUserById(int id) {
        if (users == null) {
            return null;
        }
        for (User user : users) {
            if (user != null && user.getId() == id) {
                return user;
            }
        }
        return null;
    }

    // ==================== GESTIÓN DE CONEXIONES RMI ====================

    /* obtiene la interfaz de un cliente para ejecutar sus métodos usando username */
    private ClientsInterface getClientInterface(String username) throws RemoteException {
        if (username == null) {
            return null;
        }
        User user = getUserByUsername(username);
        return getClientInterface(user);
    }

    /* obtiene la interfaz de un cliente por usuario */
 /* todo: revisar: ahora valida null antes de usar y maneja mejor los errores */
    private ClientsInterface getClientInterface(User user) throws RemoteException {
        if (user == null) {
            System.out.println("Usuario es null al obtener interfaz de cliente");
            return null;
        }

        System.out.println("Buscando a " + user);
        for (User con : connections.keySet()) {
            System.out.println(con);
        }

        String con = this.connections.get(user);
        if (con == null) {
            System.err.println("Usuario " + user.getUsername() + " no está en la lista de conexiones");
            return null;
        }

        String url = "rmi://" + con + "/client";
        try {
            ClientsInterface client = (ClientsInterface) Naming.lookup(url);
            return client;
        } catch (Exception e) {
            System.err.println("Error obteniendo interfaz de cliente: " + e.getMessage());
            return null;
        }
    }

    // ==================== GESTIÓN DE INVITACIONES ====================

    /* envia una invitación */
    public boolean sendFriendInvite(String sender, String receiver) throws RemoteException {
        // primero sube la request a la bd y después intenta enviar la soli al usuario en si
        DatabaseManager dbm = DatabaseManager.getInstance();
        User userSender = getUserByUsername(sender);
        User userReceiver = getUserByUsername(receiver);
        if (userSender == null || userReceiver == null) {
            return false;
        }
        int senderId = userSender.getId();
        int receiverId = userReceiver.getId();
        if (dbm.friendRequestExists(senderId, receiverId)) {
            return true;
        }
        boolean r = dbm.sendFriendRequest(senderId, receiverId);

        /* todo: revisar: ahora verifica que el cliente esté conectado antes de notificar */
        ClientsInterface client = getClientInterface(receiver);
        if (client != null) {
            client.friendInviteReceived(sender);
        }
        return r;
    }

    /* acepta una invitación de amistad */
 /* todo: revisar: corregido bug del if vacío y lógica incorrecta en userAcceptedRequest */
    public boolean acceptFriendInvite(String sender, String receiver) throws RemoteException {
        User uReceiver = getUserByUsername(receiver);
        User uSender = getUserByUsername(sender);
        if (uReceiver == null || uSender == null) {
            System.out.println("Usuario no encontrado");
            return false;
        }
        DatabaseManager dbm = DatabaseManager.getInstance();
        ArrayList<FriendRequest> friendRequests = (ArrayList<FriendRequest>) dbm.getReceivedFriendRequests(uReceiver.getId());
        FriendRequest friendRequest = getFRFromListUsingUsernames(friendRequests, uSender, uReceiver);
        if (friendRequest == null) {
            System.out.println("No se encontro el friend request");
            return false;
        }
        // ya agrega la amistad
        dbm.acceptFriendRequest(friendRequest.getId(), uSender.getId(), uReceiver.getId());

        /* actualizar lista de usuarios para reflejar la nueva amistad */
        updateUsers();

        /* notificar a ambos usuarios sobre la nueva amistad */
        new Thread(() -> notifyFriendsConnected(uSender)).start();
        new Thread(() -> notifyFriendsConnected(uReceiver)).start();

        /* todo: revisar: ahora notifica al usuario que recibió la solicitud (receiver), no al sender */
        new Thread(() -> userAcceptedRequest(uReceiver, uSender)).start();
        return true;
    }

    /* busca un friend request en la lista usando los usuarios */
    private FriendRequest getFRFromListUsingUsernames(ArrayList<FriendRequest> friendRequests, User sender, User receiver) {
        if (friendRequests == null || sender == null || receiver == null) {
            return null;
        }
        for (FriendRequest friendRequest : friendRequests) {
            if (friendRequest.getRequesterId() == sender.getId() && friendRequest.getRecipientId() == receiver.getId()) {
                return friendRequest;
            }
        }
        return null;
    }

    // ==================== NOTIFICACIONES ====================

    /* actualizar las invitaciones de un usuario (que se acaba de conectar) */
    private void updateFriendInvites(User user) {
        if (user == null) {
            System.out.println("Usuario es null");
            return;
        }
        System.out.println("Updating friend invites...");
        DatabaseManager dbm = DatabaseManager.getInstance();
        ArrayList<FriendRequest> fRequests = (ArrayList<FriendRequest>) dbm.getReceivedFriendRequests(user.getId());
        System.out.println(fRequests.size() + " invitaciones pendientes para " + user.getUsername());
        for (FriendRequest fRequest : fRequests) {
            try {
                notifyFriendInvite(fRequest.getRequesterId(), fRequest.getRecipientId());
            } catch (RemoteException e) {
                System.err.println("Error notifying friend invite: " + e.getMessage());
            }
        }
        ArrayList<FriendRequest> fSendedRequests = (ArrayList<FriendRequest>) dbm.getSentFriendRequests(user.getId());
        System.out.println(fSendedRequests.size() + " invitaciones enviadas pendientes por " + user.getUsername());
        for (FriendRequest fRequest : fSendedRequests) {
            try {
                notifySendedFriendRequest(fRequest.getRequesterId(), fRequest.getRecipientId());
            } catch (RemoteException e) {
                System.err.println("Error notifying friend invite: " + e.getMessage());
            }
        }
    }

    /* notifica a un usuario sobre una invitación recibida */
 /* todo: revisar: ahora valida null antes de usar getUserById */
    private void notifyFriendInvite(int idSender, int idReceiver) throws RemoteException {
        User receiver = getUserById(idReceiver);
        User sender = getUserById(idSender);
        if (receiver == null || sender == null) {
            return;
        }
        ClientsInterface client = getClientInterface(receiver.getUsername());
        if (client == null) {
            return;
        }
        client.friendInviteReceived(sender.getUsername());
    }

    /* notifica a un usuario sobre una invitación que envió */
 /* todo: revisar: ahora valida null antes de usar getUserById */
    private void notifySendedFriendRequest(int idSender, int idReceiver) throws RemoteException {
        User sender = getUserById(idSender);
        User receiver = getUserById(idReceiver);
        if (sender == null || receiver == null) {
            return;
        }
        ClientsInterface client = getClientInterface(sender.getUsername());
        if (client == null) {
            return;
        }
        client.addSendedFriendInvite(receiver.getUsername());
    }

    /* notifica a los amigos cuando un usuario se conecta */
 /* todo: revisar: ahora valida null correctamente y maneja mejor los errores */
    private void notifyFriendsConnected(User user) {
        if (user == null) {
            System.out.println("Usuario es null");
            return;
        }
        ArrayList<User> friends = user.getFriends();
        if (friends == null) {
            System.out.println(user.getUsername() + " no tiene amigos?");
            return;
        }
        System.out.println(friends.size() + " amigos para notificar sobre " + user.getUsername());
        /* todo: revisar: notifica a los amigos del usuario que se conectó sobre su conexión */
        for (User friend : friends) {
            if (friend != null && connectedUsers.contains(friend)) {
                try {
                    notifyFriendConnected(user, friend);
                } catch (Exception e) {
                    System.err.println("Error notifying friend connected: " + e.getMessage());
                }
            }
        }
    }

    /* notifica de la conexión de un amigo */
 /* todo: revisar: ahora valida que el cliente no sea null antes de llamar */
    private void notifyFriendConnected(User user, User friend) throws RemoteException {
        ClientsInterface client = getClientInterface(friend);
        if (client == null) {
            System.err.println("No se pudo obtener interfaz del amigo " + friend.getUsername());
            return;
        }
        client.notifyUserConnected(user);
    }

    /* notifica a los amigos cuando un usuario se desconecta */
 /* todo: revisar: nueva funcionalidad para notificar desconexiones */
    private void notifyFriendsDisconnected(User user) {
        if (user == null) {
            return;
        }
        ArrayList<User> friends = user.getFriends();
        if (friends == null) {
            return;
        }
        for (User friend : friends) {
            if (friend != null && connectedUsers.contains(friend)) {
                try {
                    ClientsInterface client = getClientInterface(friend);
                    if (client != null) {
                        client.notifyUserDisconnected(user);
                    }
                } catch (Exception e) {
                    System.err.println("Error notifying friend disconnected: " + e.getMessage());
                }
            }
        }
    }

    /* notifica al usuario que su solicitud fue aceptada */
 /* todo: revisar: ahora recibe el usuario que aceptó y el usuario que recibió la aceptación */
    private void userAcceptedRequest(User receiver, User sender) {
        try {
            ClientsInterface client = getClientInterface(receiver);
            if (client == null) {
                System.out.println("Usuario no conectado");
                return;
            }
            client.friendInviteAccepted(sender);
        } catch (RemoteException e) {
            System.err.println("Error en ServerState: " + e.getMessage());
        }
    }

    // ==================== GESTIÓN DE CONEXIONES ====================

    /* añade una conexión a la lista de conexiones y usuarios conectados */
    private void addConnectedUser(User result, String host, int port) {
        if (result == null) {
            return;
        }
        System.out.println("Adding connected user...");
        connectedUsers.add(result);
        String name = host + ":" + port;
        connections.put(result, name);
        System.out.println("Notificando usuarios conectados");
        notifyFriendsConnected(result);
    }

    // ==================== ACTUALIZACIÓN DE DATOS ====================

    /* actualiza la lista de usuarios desde la base de datos */
 /* todo: revisar: ahora maneja correctamente cuando friends es null */
    private void updateUsers() {
        DatabaseManager dbm = DatabaseManager.getInstance();
        /* cargar todos los users existente */
        users = (ArrayList<User>) dbm.getAllUsers();
        if (users == null) {
            users = new ArrayList<>();
            return;
        }
        for (User user : users) {
            if (user == null) {
                continue;
            }
            ArrayList<User> friends = (ArrayList<User>) dbm.getUserFriends(user.getId());
            if (friends == null) {
                System.out.println("BD devuelve null friends para " + user.getUsername());
                friends = new ArrayList<>();
            }
            System.out.println("Estableciendo " + friends.size() + " amigos para " + user.getUsername());
            user.setFriends(friends);
        }
    }
}
