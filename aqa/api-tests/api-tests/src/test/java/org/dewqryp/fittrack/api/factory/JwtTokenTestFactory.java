package org.dewqryp.fittrack.api.factory;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

public final class JwtTokenTestFactory {
    private JwtTokenTestFactory() {}

    public static String createExpiredJHwtToken(){
        String secret = System.getenv("JWT_SECRET");

        if(secret == null || secret.isBlank()){
            throw new IllegalStateException("JWT_SECRET is not set");
        }
        SecretKey secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));

        Instant issuedAt = Instant.now().minusSeconds(7200);
        Instant expiresAt = Instant.now().minusSeconds(3600);

        return Jwts.builder().subject(UUID.randomUUID().toString())
                .claim("email", "expired@example.com")
                .claim("role", "USER")
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(expiresAt))
                .signWith(secretKey)
                .compact();
    }
}
