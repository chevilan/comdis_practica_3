package com.example.comdis_practica_3.common.models;

import java.io.Serializable;
import java.sql.Timestamp;

public class Friendship implements Serializable {
    private static final long serialVersionUID = 2L;

    private int id;
    private int userId;
    private int friendId;
    private Timestamp friendshipDate;

    public Friendship() {}

    public Friendship(int userId, int friendId) {
        this.userId = userId;
        this.friendId = friendId;
    }

    public Friendship(int userId, int friendId, Timestamp friendshipDate) {
        this.userId = userId;
        this.friendId = friendId;
        this.friendshipDate = friendshipDate;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getFriendId() {
        return friendId;
    }

    public void setFriendId(int friendId) {
        this.friendId = friendId;
    }

    public Timestamp getFriendshipDate() {
        return friendshipDate;
    }

    public void setFriendshipDate(Timestamp friendshipDate) {
        this.friendshipDate = friendshipDate;
    }

    @Override
    public String toString() {
        return "Friendship{" +
                "id=" + id +
                ", userId=" + userId +
                ", friendId=" + friendId +
                ", friendshipDate=" + friendshipDate +
                '}';
    }
}

