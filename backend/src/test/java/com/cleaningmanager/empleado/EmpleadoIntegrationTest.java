package com.cleaningmanager.empleado;

import com.cleaningmanager.AbstractIntegrationTest;
import com.cleaningmanager.TestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Empleados y acceso a la aplicacion")
class EmpleadoIntegrationTest extends AbstractIntegrationTest {

    @Test
    @DisplayName("normaliza el DNI y no permite repetirlo")
    void dniUnico() throws Exception {
        var datos = TestData.empleado("Pepe");
        datos.put("dni", "12.345.678-z");
        var creado = postJson(admin, "/api/empleados", datos, status().isCreated());
        assertThat(creado.get("dni").asText()).isEqualTo("12345678Z");
        assertThat(creado.has("username")).isFalse();

        datos.put("dni", "12345678Z");
        postJson(admin, "/api/empleados", datos, status().isConflict());
    }

    @Test
    @DisplayName("dar de baja a un empleado le bloquea el acceso")
    void bajaBloqueaAcceso() throws Exception {
        var datos = TestData.empleado("Rosa");
        long id = postJson(admin, "/api/empleados", datos, status().isCreated()).get("id").asLong();
        var conAcceso = putJson(admin, "/api/empleados/" + id + "/acceso",
                Map.of("username", "rosa", "password", "rosa-1234"), status().isOk());
        assertThat(conAcceso.get("username").asText()).isEqualTo("rosa");
        assertThat(conAcceso.get("accesoActivo").asBoolean()).isTrue();
        login("rosa", "rosa-1234");

        datos.put("activo", false);
        var deBaja = putJson(admin, "/api/empleados/" + id, datos, status().isOk());
        assertThat(deBaja.get("accesoActivo").asBoolean()).isFalse();

        postJson(null, "/api/auth/login", Map.of("username", "rosa", "password", "rosa-1234"),
                status().isUnauthorized());
    }

    @Test
    @DisplayName("no deja usar un nombre de usuario que ya existe")
    void usernameUnico() throws Exception {
        long id = postJson(admin, "/api/empleados", TestData.empleado("Juan"), status().isCreated()).get("id").asLong();
        putJson(admin, "/api/empleados/" + id + "/acceso", Map.of("username", "Admin", "password", "juan-1234"),
                status().isConflict());
    }
}
