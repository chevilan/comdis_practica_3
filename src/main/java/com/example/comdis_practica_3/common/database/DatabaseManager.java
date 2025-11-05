package com.example.comdis_practica_3.common.database;

import com.example.comdis_practica_3.common.constants.Constants;
import com.example.comdis_practica_3.common.models.User;
import com.example.comdis_practica_3.common.models.Friendship;
import com.example.comdis_practica_3.common.models.FriendRequest;
import com.example.comdis_practica_3.common.security.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * clase para acceder a los datos de la bd
 */
public class DatabaseManager {
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        connect();
    }

    /**
     * singleto
     */
    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * conectarse a la bd
     */
    private void connect() {
        try {
            // Cargar el driver de PostgreSQL
            try {
                Class.forName("org.postgresql.Driver");
            } catch (ClassNotFoundException e) {
                System.err.println("⚠ Intentando cargar PostgreSQL driver de forma alternativa...");
                // si falla, intentar la nueva forma
                try {
                    new org.postgresql.Driver();
                } catch (Exception ex) {
                    System.err.println("✗ Driver PostgreSQL no encontrado: " + ex.getMessage());
                }
            }

            this.connection = DriverManager.getConnection(
                    Constants.DB_URL,
                    Constants.DB_USER,
                    Constants.DB_PASSWORD
            );
            System.out.println("✓ Conectado a PostgreSQL exitosamente");
        } catch (SQLException e) {
            System.err.println("✗ Error al conectar a la BD: " + e.getMessage());
            System.err.println("  URL: " + Constants.DB_URL);
        }
    }

    /**
     * cerrar conexion
     */
    public void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Desconectado de la BD");
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al desconectar: " + e.getMessage());
        }
    }

    /**
     * registrar usuario
     */
    public boolean registerUser(String username, String password) {
        String sql = "INSERT INTO users (username, password, salt) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            String salt = PasswordUtil.generateSaltBase64(16);
            String hash = PasswordUtil.sha256Base64(password, salt);

            stmt.setString(1, username);
            stmt.setString(2, hash);
            stmt.setString(3, salt);
            stmt.executeUpdate();

            System.out.println("✓ Usuario " + username + " registrado (hash+salt)");
            return true;
        } catch (SQLException e) {
            System.err.println("✗ Error al registrar usuario: " + e.getMessage());
            return false;
        }
    }

    /**
     * logear usuario (devuelve el usuario completo)
     */
    public User loginUser(String username, String password) {
        String sql = "SELECT id, username, password, salt, registration_date FROM users WHERE username = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("id");
                String user = rs.getString("username");
                String storedHash = rs.getString("password");
                String salt = rs.getString("salt");
                Timestamp regDate = rs.getTimestamp("registration_date");

                // Generar hash de la contraseña introducida
                String inputHash = PasswordUtil.sha256Base64(password, salt);

                if (storedHash.equals(inputHash)) {
                    System.out.println("✓ Login exitoso para usuario: " + username);
                    return new User(id, user, null, regDate);
                } else {
                    System.out.println("✗ Contraseña incorrecta para usuario: " + username);
                }
            } else {
                System.out.println("✗ Usuario no encontrado: " + username);
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al hacer login: " + e.getMessage());
        }
        return null;
    }


    /**
     * obtener usuario por id
     */
    public User getUserById(int id) {
        String sql = "SELECT id, username, password, registration_date FROM users WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("id");
                String username = rs.getString("username");
                String password = rs.getString("password");
                Timestamp regDate = rs.getTimestamp("registration_date");
                return new User(userId, username, password, regDate);
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al obtener usuario: " + e.getMessage());
        }
        return null;
    }

    /**
     * obtener usuario por username (unico)
     */
    public User getUserByUsername(String username) {
        String sql = "SELECT id, username, password, registration_date FROM users WHERE username = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("id");
                String user = rs.getString("username");
                String pass = rs.getString("password");
                Timestamp regDate = rs.getTimestamp("registration_date");
                return new User(id, user, pass, regDate);
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al obtener usuario: " + e.getMessage());
        }
        return null;
    }

    /**
     * obtener todos los usuarios
     */
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, username, password, registration_date FROM users ORDER BY username";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String username = rs.getString("username");
                String password = rs.getString("password");
                Timestamp regDate = rs.getTimestamp("registration_date");
                users.add(new User(id, username, password, regDate));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al obtener usuarios: " + e.getMessage());
        }
        return users;
    }

    /**
     * eliminar usuario
     */
    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            int rowsDeleted = stmt.executeUpdate();
            if (rowsDeleted > 0) {
                System.out.println("✓ Usuario ID " + userId + " eliminado");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al eliminar usuario: " + e.getMessage());
        }
        return false;
    }

    /**
     * checkear disponibilidad usuario
     */
    public boolean usernameExists(String username) {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.err.println("✗ Error al verificar username: " + e.getMessage());
        }
        return false;
    }

    // ========== MÉTODOS DE AMISTAD ==========

    /**
     * crear una amistad (directamente)
     */
    public boolean addFriendship(int userId, int friendId) {
        String sql = "INSERT INTO friendships (user_id, friend_id) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, friendId);
            stmt.executeUpdate();
            System.out.println("✓ Amistad agregada entre usuarios " + userId + " y " + friendId);
            return true;
        } catch (SQLException e) {
            System.err.println("✗ Error al agregar amistad: " + e.getMessage());
            return false;
        }
    }

    /**
     * eliminar amistad
     */
    public boolean removeFriendship(int userId, int friendId) {
        String sql = "DELETE FROM friendships WHERE (user_id = ? AND friend_id = ?) OR (user_id = ? AND friend_id = ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, friendId);
            stmt.setInt(3, friendId);
            stmt.setInt(4, userId);
            int rowsDeleted = stmt.executeUpdate();
            if (rowsDeleted > 0) {
                System.out.println("✓ Amistad eliminada entre usuarios " + userId + " y " + friendId);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al eliminar amistad: " + e.getMessage());
        }
        return false;
    }

    /**
     * obtener lista de amigos de usuario
     */
    public List<User> getUserFriends(int userId) {
        List<User> friends = new ArrayList<>();
        String sql = "SELECT u.id, u.username, u.password, u.registration_date " +
                     "FROM users u " +
                     "INNER JOIN friendships f ON (u.id = f.friend_id OR u.id = f.user_id) " +
                     "WHERE (f.user_id = ? OR f.friend_id = ?) AND u.id != ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            stmt.setInt(3, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                String username = rs.getString("username");
                String password = rs.getString("password");
                Timestamp regDate = rs.getTimestamp("registration_date");
                friends.add(new User(id, username, password, regDate));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al obtener amigos: " + e.getMessage());
        }
        System.out.println(friends.size() + " amigos de user " + userId);
        return friends;
    }

    /**
     * verificar si dos usuarios son amigos
     */
    public boolean areFriends(int userId, int friendId) {
        String sql = "SELECT 1 FROM friendships WHERE (user_id = ? AND friend_id = ?) OR (user_id = ? AND friend_id = ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, friendId);
            stmt.setInt(3, friendId);
            stmt.setInt(4, userId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.err.println("✗ Error al verificar amistad: " + e.getMessage());
        }
        return false;
    }

    /**
     * obtener todas las amistades
     */
    public List<Friendship> getAllFriendships() {
        List<Friendship> friendships = new ArrayList<>();
        String sql = "SELECT id, user_id, friend_id, friendship_date FROM friendships";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int userId = rs.getInt("user_id");
                int friendId = rs.getInt("friend_id");
                Timestamp friendshipDate = rs.getTimestamp("friendship_date");
                Friendship friendship = new Friendship(userId, friendId, friendshipDate);
                friendship.setId(id);
                friendships.add(friendship);
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al obtener amistades: " + e.getMessage());
        }
        return friendships;
    }
    /**
     * enviar solicitud de amistad
     */
    public boolean sendFriendRequest(int requesterId, int recipientId) {
        String sql = "INSERT INTO friend_requests (requester_id, recipient_id) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, requesterId);
            stmt.setInt(2, recipientId);
            stmt.executeUpdate();
            System.out.println("✓ Solicitud de amistad enviada de " + requesterId + " a " + recipientId);
            return true;
        } catch (SQLException e) {
            System.err.println("✗ Error al enviar solicitud: " + e.getMessage());
            return false;
        }
    }

    /**
     * obtener todas las solicitudes recibidas de un usuario
     */
    public List<FriendRequest> getReceivedFriendRequests(int recipientId) {
        List<FriendRequest> requests = new ArrayList<>();
        String sql = "SELECT id, requester_id, recipient_id, request_date FROM friend_requests WHERE recipient_id = ? ORDER BY request_date DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, recipientId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                int requesterId = rs.getInt("requester_id");
                int recId = rs.getInt("recipient_id");
                Timestamp requestDate = rs.getTimestamp("request_date");
                FriendRequest request = new FriendRequest(requesterId, recId, requestDate);
                request.setId(id);
                requests.add(request);
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al obtener solicitudes recibidas: " + e.getMessage());
        }
        return requests;
    }

    /**
     * obtener las solicitudes enviadas por un usuario
     */
    public List<FriendRequest> getSentFriendRequests(int requesterId) {
        List<FriendRequest> requests = new ArrayList<>();
        String sql = "SELECT id, requester_id, recipient_id, request_date FROM friend_requests WHERE requester_id = ? ORDER BY request_date DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, requesterId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                int reqId = rs.getInt("requester_id");
                int recipientId = rs.getInt("recipient_id");
                Timestamp requestDate = rs.getTimestamp("request_date");
                FriendRequest request = new FriendRequest(reqId, recipientId, requestDate);
                request.setId(id);
                requests.add(request);
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al obtener solicitudes enviadas: " + e.getMessage());
        }
        return requests;
    }

    /**
     * aceptar solicitud de amistad
     */
    public boolean acceptFriendRequest(int requestId, int requesterId, int recipientId) {
        try {
            // transicion
            connection.setAutoCommit(false);

            // agregar amistad
            addFriendship(requesterId, recipientId);

            // borrar solicitud
            String deleteSql = "DELETE FROM friend_requests WHERE id = ?";
            try (PreparedStatement stmt = connection.prepareStatement(deleteSql)) {
                stmt.setInt(1, requestId);
                stmt.executeUpdate();
            }
            // commitear
            connection.commit();
            System.out.println("✓ Solicitud de amistad aceptada");
            return true;
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("✗ Error al revertir transacción: " + rollbackEx.getMessage());
            }
            System.err.println("✗ Error al aceptar solicitud: " + e.getMessage());
            return false;
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("✗ Error al restaurar autocommit: " + e.getMessage());
            }
        }
    }

    /**
     * declinar solicitud de amistad
     */
    public boolean rejectFriendRequest(int requestId) {
        String sql = "DELETE FROM friend_requests WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, requestId);
            int rowsDeleted = stmt.executeUpdate();
            if (rowsDeleted > 0) {
                System.out.println("✓ Solicitud de amistad rechazada");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al rechazar solicitud: " + e.getMessage());
        }
        return false;
    }

    /**
     * verificar amistad pendiente
     */
    public boolean friendRequestExists(int requesterId, int recipientId) {
        String sql = "SELECT 1 FROM friend_requests WHERE requester_id = ? AND recipient_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, requesterId);
            stmt.setInt(2, recipientId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.err.println("✗ Error al verificar solicitud: " + e.getMessage());
        }
        return false;
    }

    /**
     * obtener solicitudes pendientes
     */
    public List<FriendRequest> getAllFriendRequests() {
        List<FriendRequest> requests = new ArrayList<>();
        String sql = "SELECT id, requester_id, recipient_id, request_date FROM friend_requests ORDER BY request_date DESC";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int requesterId = rs.getInt("requester_id");
                int recipientId = rs.getInt("recipient_id");
                Timestamp requestDate = rs.getTimestamp("request_date");
                FriendRequest request = new FriendRequest(requesterId, recipientId, requestDate);
                request.setId(id);
                requests.add(request);
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al obtener solicitudes: " + e.getMessage());
        }
        return requests;
    }

    /**
     * verificar conexion
     */
    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            System.err.println("✗ Error al verificar conexión: " + e.getMessage());
            return false;
        }
    }

    /**
     * reconectar
     */
    public boolean reconnect() {
        disconnect();
        connect();
        return isConnected();
    }

    // ========== MÉTODOS DE CONTRASEÑA ==========

    /**
     * verificar contraseña de usuario
     */

    public boolean verifyUserPassword(String username, String password){
        String sql = "SELECT password, salt FROM users WHERE username = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)){
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()){
                String storedHash = rs.getString("password");
                String salt = rs.getString("salt");
                String incomingHash = PasswordUtil.sha256Base64(password, salt);
                return storedHash.equals(incomingHash);
            }
        }catch (SQLException e){
            System.err.println("Error al verificar contraseña: " + e.getMessage());
        }
        return false;
    }

    /**
     * actualiza la contraseña de un usuario
     */

    public boolean updateUserPassword(String username, String newPassword){
        String sql = "UPDATE users SET password = ?, salt = ? WHERE username = ?";
        try(PreparedStatement stmt = connection.prepareStatement(sql)){
            String salt = PasswordUtil.generateSaltBase64(16);
            String hash = PasswordUtil.sha256Base64(newPassword, salt);

            stmt.setString(1, hash);
            stmt.setString(2, salt);
            stmt.setString(3, username);
            int rows = stmt.executeUpdate();

            if (rows > 0){
                System.out.println("Contraseña actualizada (hash+salt) para usuario: " + username);
                return true;
            }
        } catch (SQLException e){
            System.err.println("Error al actualizar contraseña: " + e.getMessage());
        }
        return false;
    }
}
