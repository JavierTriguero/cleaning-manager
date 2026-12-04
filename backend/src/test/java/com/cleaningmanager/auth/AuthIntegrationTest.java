package com.cleaningmanager.auth;

import com.cleaningmanager.AbstractIntegrationTest;
import com.cleaningmanager.TestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Autenticacion y permisos")
class AuthIntegrationTest extends AbstractIntegrationTest {

    @Test
    @DisplayName("el login devuelve el usuario con sus roles, sin distinguir mayusculas en el usuario")
    void loginOk() throws Exception {
        var body = postJson(null, "/api/auth/login", Map.of("username", "ADMIN", "password", ADMIN_PASSWORD),
                status().isOk());
        assertThat(body.get("user").get("username").asText()).isEqualTo("admin");
        assertThat(body.get("user").get("roles").get(0).asText()).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("una contrasena incorrecta da 401 con mensaje generico")
    void wrongPassword() throws Exception {
        var body = postJson(null, "/api/auth/login", Map.of("username", "admin", "password", "mala"),
                status().isUnauthorized());
        assertThat(body.get("message").asText()).isEqualTo("Credenciales incorrectas");
    }

    @Test
    @DisplayName("sin token o con un token manipulado no se accede")
    void requiresValidToken() throws Exception {
        getJson(null, "/api/clientes", status().isUnauthorized());
        getJson("Bearer no-es-un-token", "/api/clientes", status().isUnauthorized());
    }

    @Test
    @DisplayName("un operario no puede entrar en las pantallas de oficina")
    void operarioIsForbiddenInOffice() throws Exception {
        long id = postJson(admin, "/api/empleados", TestData.empleado("Lucia"), status().isCreated()).get("id").asLong();
        putJson(admin, "/api/empleados/" + id + "/acceso", Map.of("username", "lucia", "password", "lucia-1234"),
                status().isOk());

        String operario = login("lucia", "lucia-1234");

        getJson(operario, "/api/auth/me", status().isOk());
        getJson(operario, "/api/clientes", status().isForbidden());
        getJson(operario, "/api/empleados", status().isForbidden());
    }

    @Test
    @DisplayName("cambiar la contrasena exige la actual y no cierra la sesion si es incorrecta")
    void changePassword() throws Exception {
        postJson(admin, "/api/auth/password",
                Map.of("currentPassword", "no-es-esta", "newPassword", "nueva-contrasena"), status().isBadRequest());

        postJson(admin, "/api/auth/password",
                Map.of("currentPassword", ADMIN_PASSWORD, "newPassword", "nueva-contrasena"), status().isNoContent());

        login("admin", "nueva-contrasena");
    }
}
