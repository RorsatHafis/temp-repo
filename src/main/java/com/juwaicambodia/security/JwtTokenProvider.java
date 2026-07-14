package com.juwaicambodia.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class JwtTokenProvider {

    @Value("${app.jwt.secret}")
    private String jwtSecret;
 
    @Value("${app.jwt.expiration}")
    private long jwtExpirationMs;

    public String generateToken (Long userId, String email, String role) {

        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("email", email)
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(getSigningKey())
                .compact();

    }

    public String getEmailFromToken (String token) {

        return parseClaims(token).get("email", String.class);

    }
 
    public Long getUserIdFromToken (String token) {

        return Long.valueOf(parseClaims(token).getSubject());

    }
 
    public String getRoleFromToken (String token) {

        return parseClaims(token).get("role", String.class);

    }
 
    
    public long getExpirationMs () {

        return jwtExpirationMs;

    }

    public boolean validateToken (String token) {

        try {

            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);

            return true;

        } catch (ExpiredJwtException ex) {

            log.debug("JWT token has expired");

        } catch (MalformedJwtException ex) {

            log.warn("JWT token is malformed");

        } catch (SecurityException ex) {

            log.warn("JWT signature validation failed");

        } catch (IllegalArgumentException ex) {

            log.warn("JWT token is empty or null");

        }

        return false;

    }

    private Claims parseClaims (String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

    }

    private SecretKey getSigningKey () {

        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);

    }
    
}
