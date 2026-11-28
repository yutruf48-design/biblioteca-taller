package com.example.backend.security.jwt;

import com.example.backend.repository.PermisoRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtils {

    private static final String ISSUER = "backend-taller1";

    private final SecretKey key;
    private final long expirationMs;
    private final JwtParser parser;
    private final PermisoRepository permisos;

    // Prepara la clave de firma y el validador de tokens.
    public JwtUtils(
            @Value("${jwt.secret.key}") String secretBase64,
            @Value("${jwt.time.expiration}") long expirationMs,
            PermisoRepository permisos
    ) {
        if (expirationMs < 1000 || expirationMs > 86400000) {
            throw new IllegalArgumentException(
                    "La duración del token debe estar entre 1000 y 86400000 milisegundos"
            );
        }

        this.key = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secretBase64)
        );

        this.expirationMs = expirationMs;
        this.permisos = permisos;

        this.parser = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(ISSUER)
                .build();
    }

    // Consulta la versión actual de sesión del usuario.
    public long getSessionVersion(String login) {
        return permisos.version(login);
    }

    // Genera un token utilizando la versión actual de sesión.
    public String generateToken(String login) {
        return generateToken(login, getSessionVersion(login));
    }

    // Genera un token con la versión leída antes de autenticar.
    public String generateToken(String login, long version) {
        long now = System.currentTimeMillis();

        return Jwts.builder()
                .issuer(ISSUER)
                .subject(login)
                .id(UUID.randomUUID().toString())
                .claim("ver", version)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expirationMs))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    // Valida la firma, expiración y versión antes de devolver el login.
    public String getUsernameFromToken(String token) {
        Claims claims = parser.parseSignedClaims(token).getPayload();

        if (claims.getExpiration() == null
                || claims.getIssuedAt() == null
                || claims.getSubject() == null
                || claims.getSubject().isBlank()) {
            throw new IllegalArgumentException("Token incompleto");
        }

        Number version = claims.get("ver", Number.class);

        if (version == null
                || version.longValue() != permisos.version(claims.getSubject())) {
            throw new IllegalArgumentException("Sesión revocada");
        }

        return claims.getSubject();
    }

    // Indica si el token supera las validaciones.
    public boolean isTokenValid(String token) {
        try {
            getUsernameFromToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // Devuelve la duración del token en segundos.
    public long getExpirationSeconds() {
        return expirationMs / 1000;
    }
}