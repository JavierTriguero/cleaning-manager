package com.cleaningmanager.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Configuracion del firmado de tokens. Se mapea desde {@code app.jwt.*}.
 *
 * @param secret     clave HMAC en Base64, de al menos 256 bits para HS256
 * @param expiration validez del token emitido en el login
 * @param issuer     valor del claim {@code iss}
 */
@Validated
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        @NotBlank String secret,
        Duration expiration,
        String issuer
) {
    public JwtProperties {
        if (expiration == null) {
            expiration = Duration.ofHours(1);
        }
        if (issuer == null || issuer.isBlank()) {
            issuer = "cleaning-manager";
        }
    }
}
