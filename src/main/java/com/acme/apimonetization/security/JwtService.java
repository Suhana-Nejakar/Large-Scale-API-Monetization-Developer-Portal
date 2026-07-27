package com.acme.apimonetization.security;

import com.acme.apimonetization.auth.UserAccount;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;

@Service
public class JwtService {
    private final javax.crypto.SecretKey key;
    private final Duration expiration;
    public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration}") Duration expiration) {
        if (secret.getBytes(StandardCharsets.UTF_8).length < 32) throw new IllegalArgumentException("JWT secret must contain at least 32 bytes");
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); this.expiration = expiration;
    }
    public String create(UserAccount user) {
        var now = new Date();
        return Jwts.builder().subject(user.getId().toString()).claim("email", user.getEmail()).claim("role", user.getRole().name())
                .issuedAt(now).expiration(Date.from(now.toInstant().plus(expiration))).signWith(key).compact();
    }
    public Claims parse(String token) { return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload(); }
    public long expiresInSeconds() { return expiration.toSeconds(); }
}
