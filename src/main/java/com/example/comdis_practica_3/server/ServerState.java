package com.example.comdis_practica_3.server;

import com.example.comdis_practica_3.common.models.User;
import java.util.ArrayList;

public class ServerState {
    ArrayList<User> users = new ArrayList<>();

    public ServerState() {}

    public ArrayList<User> getUsers() {
        return users;
    }

    public boolean registerUser(User user) {
        if (users.contains(user))
            return false;
        users.add(user);
        System.out.println("User " + user.getUsername() + " has been registered!");
        return true;
    }

    public boolean unregisterUser(User user) {
        if (!users.contains(user))
            return false;
        users.remove(user);
        return true;
    }
}
