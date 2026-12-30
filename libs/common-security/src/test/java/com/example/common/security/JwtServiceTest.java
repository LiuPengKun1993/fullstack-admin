package com.example.common.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private static final String SECRET = "test-jwt-secret-0123456789-abcdefghijklmnop";

    @Test
    void generatedTokenShouldBeParsableWithSameClaims() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret(SECRET);
        properties.setExpirationSeconds(3600);
        JwtService jwtService = new JwtService(properties);

        String token = jwtService.generateToken(7L, "alice", "ADMIN");
        JwtPrincipal principal = jwtService.parseToken(token);

        assertEquals(7L, principal.user().id());
        assertEquals("alice", principal.user().username());
        assertEquals("ADMIN", principal.user().role());
        assertNotNull(principal.tokenId());
        assertNotNull(principal.expiresAt());
        assertEquals(3600, jwtService.getExpirationSeconds());
    }

    @Test
    void tamperedTokenShouldBeRejected() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret(SECRET);
        JwtService jwtService = new JwtService(properties);
        String token = jwtService.generateToken(1L, "admin", "ADMIN");
        String tampered = token.substring(0, token.length() - 2) + "xx";

        assertThrows(JwtException.class, () -> jwtService.parseToken(tampered));
    }

    @Test
    void expiredTokenShouldBeRejected() throws InterruptedException {
        JwtProperties properties = new JwtProperties();
        properties.setSecret(SECRET);
        properties.setExpirationSeconds(1);
        JwtService jwtService = new JwtService(properties);
        String token = jwtService.generateToken(1L, "admin", "ADMIN");
        Thread.sleep(1100);

        assertThrows(ExpiredJwtException.class, () -> jwtService.parseToken(token));
    }

    @Test
    void shortSecretShouldBeRejected() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("too-short");

        assertThrows(IllegalArgumentException.class, () -> new JwtService(properties));
    }
}
