package com.cleaningmanager.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Documentacion de la API en /swagger-ui.html y el contrato OpenAPI en /v3/api-docs.
 *
 * <p>El esquema {@code bearer-jwt} habilita el boton "Authorize" de Swagger UI: pega ahi
 * el token que devuelve /api/auth/login y podras probar los endpoints protegidos.</p>
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiDocumentation() {
        return new OpenAPI()
                .info(new Info()
                        .title("Gestion de limpiezas API")
                        .description("API de gestion: clientes, presupuestos, contratos, partes y personal")
                        .version("v1"))
                .components(new Components()
                        .addSecuritySchemes("bearer-jwt", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
