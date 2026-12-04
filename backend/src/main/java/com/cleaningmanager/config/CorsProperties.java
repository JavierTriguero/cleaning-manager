package com.cleaningmanager.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Origenes permitidos para peticiones cross-origin. Se mapea desde {@code app.cors.*}.
 *
 * <p>En desarrollo Vite hace de proxy hacia el backend, asi que el navegador nunca
 * emite peticiones cross-origin. Esto importa cuando frontend y backend se despliegan
 * en dominios distintos.</p>
 */
@ConfigurationProperties(prefix = "app.cors")
public record CorsProperties(List<String> allowedOrigins) {

    public CorsProperties {
        if (allowedOrigins == null || allowedOrigins.isEmpty()) {
            allowedOrigins = List.of("http://localhost:5173");
        }
    }
}
