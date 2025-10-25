package com.example.comdis_practica_3.common.models;

import java.util.ArrayList;
import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    int id;
    String username;
    String password;
    ArrayList<User> friends;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return this.username;
    }
}
