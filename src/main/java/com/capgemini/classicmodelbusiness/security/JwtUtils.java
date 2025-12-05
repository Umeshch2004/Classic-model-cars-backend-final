package com.capgemini.classicmodelbusiness.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.io.Decoders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.security.core.userdetails.UserDetails;

import java.security.Key;
import java.util.Date;
import java.util.List;
import java.util.Arrays;
import java.nio.charset.StandardCharsets;

@Component
public class JwtUtils {

    private final Key key;
    private final long jwtExpirationMs;
    private static final int MIN_KEY_BYTES = 32;

    public JwtUtils(@Value("${jwt.secret:}") String jwtSecret, @Value("${jwt.expirationMs:3600000}") long jwtExpirationMs) {
        byte[] keyBytes;
        if (jwtSecret == null || jwtSecret.isBlank()) {
            String fallback = "default_fallback_secret_which_is_padded_to_32_bytes___";
            keyBytes = Arrays.copyOf(fallback.getBytes(StandardCharsets.UTF_8), MIN_KEY_BYTES);
        } else {
            try {
                keyBytes = Decoders.BASE64.decode(jwtSecret);
            } catch (Exception ex) {
                keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
            }
            if (keyBytes.length < MIN_KEY_BYTES) {
                keyBytes = Arrays.copyOf(keyBytes, MIN_KEY_BYTES);
            }
        }
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.jwtExpirationMs = jwtExpirationMs;
    }

    public String generateToken(UserDetails userDetails) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        List<String> roles = userDetails.getAuthorities().stream()
                .map(Object::toString)
                .toList();

        return Jwts.builder()
                .setSubject(userDetails.getUsername())
                .claim("roles", roles)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String getUsernameFromToken(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(token).getBody().getSubject();
    }

    public List<String> getRolesFromToken(String token) {
        Claims claims = Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(token).getBody();
        Object roles = claims.get("roles");
        if (roles instanceof List<?>) {
            return ((List<?>) roles).stream().map(Object::toString).toList();
        }
        return List.of();
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        try {
            String username = getUsernameFromToken(token);
            return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    public boolean isTokenExpired(String token) {
        try {
            Date expiration = Jwts.parserBuilder().setSigningKey(key).build()
                    .parseClaimsJws(token).getBody().getExpiration();
            return expiration.before(new Date());
        } catch (JwtException ex) {
            return true;
        }
    }
}