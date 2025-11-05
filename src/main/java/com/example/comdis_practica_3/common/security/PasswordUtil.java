package com.example.comdis_practica_3.common.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
public class PasswordUtil {

    private static final SecureRandom RNG = new SecureRandom();

    private PasswordUtil(){
        //Clase estática
    }

    public static String generateSaltBase64(int bytes){
        byte[] salt = new byte[bytes];
        RNG.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public static String sha256Base64(String password, String saltBase64){
        try{
            byte[] salt = Base64.getDecoder().decode(saltBase64);
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] out = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64. getEncoder().encodeToString(out);
        } catch (Exception e){
            throw new RuntimeException("Error al generar el hash SHA-256", e);
        }
    }
}
