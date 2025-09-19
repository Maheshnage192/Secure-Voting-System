package com.votingapp.config;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import javax.crypto.SecretKey;
import java.util.Base64;

@Configuration
public class JwtConfig {
    
    @Value("${jwt.secret}")
    private String jwtSecret;
    
    @Bean
    public SecretKey jwtSecretKey() {
        // If the secret is too short, generate a secure key instead
        if (jwtSecret == null || jwtSecret.length() < 64) {
            System.out.println("WARNING: JWT secret is too short. Generating a secure key instead.");
            return Keys.secretKeyFor(SignatureAlgorithm.HS512);
        }
        
        try {
            // Decode base64 if it's encoded, otherwise use as-is
            byte[] keyBytes;
            if (jwtSecret.matches("^[A-Za-z0-9+/]*={0,2}$")) {
                // It looks like base64
                keyBytes = Base64.getDecoder().decode(jwtSecret);
            } else {
                // Use as plain text
                keyBytes = jwtSecret.getBytes();
            }
            
            // Ensure the key is exactly 512 bits (64 bytes)
            if (keyBytes.length < 64) {
                byte[] paddedKey = new byte[64];
                System.arraycopy(keyBytes, 0, paddedKey, 0, Math.min(keyBytes.length, 64));
                keyBytes = paddedKey;
            } else if (keyBytes.length > 64) {
                byte[] truncatedKey = new byte[64];
                System.arraycopy(keyBytes, 0, truncatedKey, 0, 64);
                keyBytes = truncatedKey;
            }
            
            return Keys.hmacShaKeyFor(keyBytes);
        } catch (Exception e) {
            System.out.println("Error processing JWT secret, generating secure key: " + e.getMessage());
            return Keys.secretKeyFor(SignatureAlgorithm.HS512);
        }
    }
}