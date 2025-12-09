package com.pravarthana.authify.Util;

import io.jsonwebtoken.security.Keys;
import java.util.Base64;

public class GenerateJwtKey {
    public static void main(String[] args) {
        // Generate a secure 512-bit key for HS512
        var key = Keys.secretKeyFor(io.jsonwebtoken.SignatureAlgorithm.HS512);
        String base64Key = Base64.getEncoder().encodeToString(key.getEncoded());
        System.out.println("Your new JWT secret key (512-bit):");
        System.out.println(base64Key);
        System.out.println("Key length: " + (base64Key.length() * 6) + " bits");
    }
}