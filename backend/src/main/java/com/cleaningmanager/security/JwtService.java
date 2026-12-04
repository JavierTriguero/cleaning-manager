package com.cleaningmanager.security;

import com.cleaningmanager.config.JwtProperties;
import com.cleaningmanager.user.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * Emite y valida los tokens de acceso HS256.
 *
 * <p>El token lleva el id, el nombre visible y los roles para que una peticion autenticada
 * no necesite tocar la base de datos. La contrapartida es que un cambio de roles no surte
 * efecto hasta que el token caduca; si eso no te vale, resuelve el usuario desde el
 * repositorio en {@link JwtAuthenticationFilter}.</p>
 */
@Service
public class JwtService {

    private static final String CLAIM_USER_ID = "uid";
    private static final String CLAIM_DISPLAY_NAME = "name";
    private static final String CLAIM_ROLES = "roles";

    private final SecretKey key;
    private final JwtProperties properties;

    public JwtService(JwtProperties properties) {
        this.properties = properties;
        byte[] secret = Decoders.BASE64.decode(properties.secret());
        if (secret.length < 32) {
            throw new IllegalStateException(
                    "app.jwt.secret debe tener al menos 256 bits (32 bytes) una vez decodificado en Base64");
        }
        this.key = Keys.hmacShaKeyFor(secret);
    }

    public String generateToken(AppUserDetails user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer(properties.issuer())
                .subject(user.username())
                .claim(CLAIM_USER_ID, user.id())
                .claim(CLAIM_DISPLAY_NAME, user.displayName())
                .claim(CLAIM_ROLES, user.roles().stream().map(Role::name).toList())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(properties.expiration())))
                .signWith(key)
                .compact();
    }

    public long expiresInSeconds() {
        return properties.expiration().toSeconds();
    }

    /**
     * Devuelve el principal si el token es valido, o vacio si la firma, el emisor
     * o la fecha de caducidad no cuadran.
     */
    public Optional<AppUserDetails> parseToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .requireIssuer(properties.issuer())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            @SuppressWarnings("unchecked")
            List<String> roles = claims.get(CLAIM_ROLES, List.class);

            return Optional.of(AppUserDetails.fromClaims(
                    claims.get(CLAIM_USER_ID, Number.class).longValue(),
                    claims.getSubject(),
                    claims.get(CLAIM_DISPLAY_NAME, String.class),
                    roles == null ? List.of() : roles
            ));
        } catch (JwtException | IllegalArgumentException ex) {
            return Optional.empty();
        }
    }
}
