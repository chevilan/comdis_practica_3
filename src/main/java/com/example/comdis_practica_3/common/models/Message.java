package com.example.comdis_practica_3.common.models;

import java.io.Serializable;
import java.sql.Timestamp;

public class Message implements Serializable {
    private static final long serialVersionUID = 4L;

    private String message;
    private Timestamp timestamp;
    private String source;
    private String destiny;

    public Message(String message, String source, String destiny){
        this.message = message;
        this.timestamp = new Timestamp(System.currentTimeMillis());
        this.source = source;
        this.destiny = destiny;
    }


    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getDestiny() {
        return destiny;
    }

    public void setDestiny(String destiny) {
        this.destiny = destiny;
    }

    @Override
    public String toString() {
        var result = "[" + source + " -> " + destiny + "]" + message + "\n";
        return result;
    }
}
