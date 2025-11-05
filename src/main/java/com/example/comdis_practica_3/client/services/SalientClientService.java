package com.example.comdis_practica_3.client.services;

import com.example.comdis_practica_3.common.interfaces.ClientInterface;
import com.example.comdis_practica_3.common.models.Message;
import java.rmi.Naming;


public class SalientClientService {

    private static SalientClientService instance = new  SalientClientService();

    private SalientClientService() {}

    public static SalientClientService getInstance() {
        return instance;
    }

    public void sendMessage(Message message, String hostPort) {
        String url = "rmi://" + hostPort + "/client";
        System.out.println("Enviando \" " + message + "\" a " + url);
        try {
            ClientInterface cl = (ClientInterface) Naming.lookup(url);
            cl.sendMessage(message);
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }

    }
}
