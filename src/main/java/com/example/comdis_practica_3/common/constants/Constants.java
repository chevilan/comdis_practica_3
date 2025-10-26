package com.example.comdis_practica_3.common.constants;

public final class Constants {
    private Constants() {}
    public static final int SERVER_PORT = 3006;
    public static final String SERVER_IP = "localhost";
    public static final String REGISTRY_URL = "rmi://" + SERVER_IP + ":" + Integer.toString(SERVER_PORT) + "/register";
    /* base de datos - neon */
    public static final String DB_URL = "jdbc:postgresql://ep-wispy-base-abagwr57.eu-west-2.aws.neon.tech/neondb?sslmode=require&channel_binding=require";
    public static final String DB_USER = "neondb_owner";
    public static final String DB_PASSWORD = "npg_kHKALU2hqBY5";
    public static final String DB_DRIVER = "org.postgresql.Driver";
}
