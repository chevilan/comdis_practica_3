package com.example.comdis_practica_3.common.constants;

public final class Constants {
    private Constants() {}
    public static final int SERVER_PORT = 3006;
    public static final String SERVER_IP = "localhost";
    public static final String REGISTRY_URL = "rmi://" + SERVER_IP + ":" + Integer.toString(SERVER_PORT) + "/register";
}
