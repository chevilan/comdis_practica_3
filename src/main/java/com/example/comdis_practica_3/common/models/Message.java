package com.example.comdis_practica_3.common.models;

import java.sql.Timestamp;

public class Message {
    String message;
    Timestamp timestamp;
    String source;
    String destiny;

    public Message(String message, String source, String destiny){
        this.message = message;
        this.timestamp = new Timestamp(System.currentTimeMillis());
        this.source = source;
        this.destiny = destiny;
    }
}
