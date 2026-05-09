package com.giteck.banksphere.identity.security;

import com.giteck.banksphere.identity.domain.*;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import java.util.stream.*;

@Service
public class JwtService {
    private final JwtProperties p;
    private final SecretKey key;

    public JwtService(JwtProperties p) {
        this.p = p;
        this.key = Keys.hmacShaKeyFor(p.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String generate(User u) {
        Instant now = Instant.now();
        return Jwts.builder().subject(u.getEmail()).claims(Map.of("uid", u.getId(), "roles", u.getRoles().stream().map(Role::getName).collect(Collectors.toSet()))).issuedAt(Date.from(now)).expiration(Date.from(now.plusSeconds(p.expirationSeconds()))).signWith(key).compact();
    }

    public String username(String token) {
        return claims(token).getSubject();
    }

    public boolean valid(String token, String user) {
        Claims c = claims(token);
        return user.equals(c.getSubject()) && c.getExpiration().after(new Date());
    }

    private Claims claims(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public long expirationSeconds() {
        return p.expirationSeconds();
    }
}
