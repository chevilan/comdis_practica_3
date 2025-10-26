package com.example.comdis_practica_3.common.models;

import java.io.Serializable;
import java.sql.Timestamp;

public class FriendRequest implements Serializable {
    private static final long serialVersionUID = 3L;

    private int id;
    private int requesterId;
    private int recipientId;
    private Timestamp requestDate;

    public FriendRequest() {}

    public FriendRequest(int requesterId, int recipientId) {
        this.requesterId = requesterId;
        this.recipientId = recipientId;
    }

    public FriendRequest(int requesterId, int recipientId, Timestamp requestDate) {
        this.requesterId = requesterId;
        this.recipientId = recipientId;
        this.requestDate = requestDate;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getRequesterId() {
        return requesterId;
    }

    public void setRequesterId(int requesterId) {
        this.requesterId = requesterId;
    }

    public int getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(int recipientId) {
        this.recipientId = recipientId;
    }

    public Timestamp getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(Timestamp requestDate) {
        this.requestDate = requestDate;
    }

    @Override
    public String toString() {
        return "FriendRequest{" +
                "id=" + id +
                ", requesterId=" + requesterId +
                ", recipientId=" + recipientId +
                ", requestDate=" + requestDate +
                '}';
    }
}

