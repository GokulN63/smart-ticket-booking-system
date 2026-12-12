package com.smartticket.auth_service.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expiration;
    private final String issuer;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expiration,
            @Value("${jwt.issuer}") String issuer) {

        this.signingKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret)
        );

        this.expiration = expiration;
        this.issuer = issuer;
    }

    public String generateToken(UserDetails userDetails) {

        long currentTime = System.currentTimeMillis();

        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(userDetails.getUsername())
                .issuer(issuer)
                .claim("roles",
                        userDetails.getAuthorities()
                                .stream()
                                .map(authority ->
                                        authority.getAuthority())
                                .toList()
                )
                .issuedAt(new Date(currentTime))
                .expiration(
                        new Date(currentTime + expiration)
                )
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    public Claims parseToken(String token) {

        return Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUsername(String token) {

        return parseToken(token).getSubject();
    }

    public long getExpiration() {

        return expiration;
    }

    public boolean isTokenValid(
            Claims claims,
            UserDetails userDetails) {

        return userDetails.getUsername()
                .equals(claims.getSubject())

                && claims.getExpiration() != null

                && claims.getExpiration()
                .after(new Date())

                && userDetails.isEnabled()

                && userDetails.isAccountNonLocked()

                && userDetails.isAccountNonExpired()

                && userDetails.isCredentialsNonExpired();
    }
}