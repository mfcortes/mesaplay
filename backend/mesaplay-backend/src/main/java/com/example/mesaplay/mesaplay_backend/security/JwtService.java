package com.example.mesaplay.mesaplay_backend.security;

import com.example.mesaplay.mesaplay_backend.auth.Mazo;
import com.example.mesaplay.mesaplay_backend.auth.UsuarioCuenta;
import com.example.mesaplay.mesaplay_backend.restaurantes.Restaurante;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationMinutes;

    public JwtService(
            @Value("${app.security.jwt.secret}") String jwtSecret,
            @Value("${app.security.jwt.expiration-minutes}") long expirationMinutes) {
        this.signingKey = buildKey(jwtSecret);
        this.expirationMinutes = expirationMinutes;
    }

    public String generateToken(UsuarioCuenta user, Restaurante restaurante, Mazo mazo) {
        Instant now = Instant.now();
        Map<String, Object> claims = new HashMap<>();
        claims.put("uid", user.getId());
        claims.put("name", user.getNombre());
        claims.put("restaurantCode", restaurante.getCodigo());
        claims.put("restaurantName", restaurante.getNombre());
        claims.put("deckId", mazo.getId());
        claims.put("deckName", mazo.getNombre());

        return Jwts.builder()
                .claims(claims)
                .subject(user.getEmail())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(expirationMinutes, ChronoUnit.MINUTES)))
                .signWith(signingKey)
                .compact();
    }

    public Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isTokenValid(String token) {
        try {
            Claims claims = extractClaims(token);
            return claims.getExpiration() != null && claims.getExpiration().after(new Date());
        } catch (Exception ex) {
            return false;
        }
    }

    private SecretKey buildKey(String jwtSecret) {
        try {
            byte[] decoded = Decoders.BASE64.decode(jwtSecret);
            if (decoded.length >= 32) {
                return Keys.hmacShaKeyFor(decoded);
            }
        } catch (Exception ignored) {
            // fallback to plain text key below
        }
        byte[] bytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(bytes.length >= 32
                ? bytes
                : (jwtSecret + "00000000000000000000000000000000").substring(0, 32).getBytes(StandardCharsets.UTF_8));
    }
}
