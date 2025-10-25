package com.example.comdis_practica_3.client;

import com.example.comdis_practica_3.common.constants.Constants;
import com.example.comdis_practica_3.common.interfaces.ServerInterface;
import com.example.comdis_practica_3.common.models.User;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.rmi.Naming;

public class Client {
    public static void main(String[] args) {
        InputStreamReader is = new InputStreamReader(System.in);
        BufferedReader br = new BufferedReader(is);
        try {
            ServerInterface s = (ServerInterface) Naming.lookup(Constants.REGISTRY_URL);
            System.out.print("Introduce tu nombre de usuario: ");
            String name = br.readLine().trim();
            System.out.print("Introduce tu contraseña: ");
            String password = br.readLine().trim();
            s.registerUser(new User(name, password));
        } catch (Exception e) {
            System.out.println("Error en el cliente: " + e.getMessage());
        }
    }
}