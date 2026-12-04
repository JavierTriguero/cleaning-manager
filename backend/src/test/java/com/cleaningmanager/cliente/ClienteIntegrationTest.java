package com.cleaningmanager.cliente;

import com.cleaningmanager.AbstractIntegrationTest;
import com.cleaningmanager.TestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Clientes y llaves")
class ClienteIntegrationTest extends AbstractIntegrationTest {

    @Test
    @DisplayName("la comunidad y su garaje son clientes distintos, cada uno con su CIF")
    void cifUnicoNormalizado() throws Exception {
        var comunidad = postJson(admin, "/api/clientes", TestData.cliente("CP Calle Mayor 1", "h-03.123.456"),
                status().isCreated());
        assertThat(comunidad.get("cif").asText()).isEqualTo("H03123456");
        assertThat(comunidad.get("destinatarioFactura").asText()).isEqualTo("ADMINISTRADOR");

        var garaje = TestData.cliente("Garaje Calle Mayor 1", "H03999888");
        garaje.put("tipo", "GARAJE");
        postJson(admin, "/api/clientes", garaje, status().isCreated());

        postJson(admin, "/api/clientes", TestData.cliente("Duplicado", "H03123456"), status().isConflict());
    }

    @Test
    @DisplayName("rechaza un CIF con formato imposible y devuelve los errores por campo")
    void validacion() throws Exception {
        postJson(admin, "/api/clientes", TestData.cliente("Raro", "12"), status().isBadRequest());

        var sinDatos = postJson(admin, "/api/clientes", Map.of("nombre", ""), status().isBadRequest());
        assertThat(sinDatos.get("fieldErrors").has("nombre")).isTrue();
        assertThat(sinDatos.get("fieldErrors").has("tipo")).isTrue();
    }

    @Test
    @DisplayName("busca por nombre, CIF o poblacion")
    void busqueda() throws Exception {
        postJson(admin, "/api/clientes", TestData.cliente("Residencial Las Palmeras", "H03000001"), status().isCreated());
        postJson(admin, "/api/clientes", TestData.cliente("Oficinas Centro", "B03000002"), status().isCreated());

        assertThat(getJson(admin, "/api/clientes?q=palmeras", status().isOk())).hasSize(1);
        assertThat(getJson(admin, "/api/clientes?q=B0300", status().isOk())).hasSize(1);
        assertThat(getJson(admin, "/api/clientes?q=elche", status().isOk())).hasSize(2);
    }

    @Test
    @DisplayName("una llave se entrega a un operario y vuelve a la oficina")
    void llaves() throws Exception {
        long clienteId = postJson(admin, "/api/clientes", TestData.cliente("CP Sol", "H03000003"), status().isCreated())
                .get("id").asLong();
        long empleadoId = postJson(admin, "/api/empleados", TestData.empleado("Ana"), status().isCreated())
                .get("id").asLong();

        long llaveId = postJson(admin, "/api/clientes/" + clienteId + "/llaves",
                Map.of("etiqueta", "SOL-1", "descripcion", "Portal y cuarto de limpieza"), status().isCreated())
                .get("id").asLong();

        var entregada = postJson(admin, "/api/llaves/" + llaveId + "/entrega", Map.of("empleadoId", empleadoId),
                status().isOk());
        assertThat(entregada.get("empleado").get("id").asLong()).isEqualTo(empleadoId);
        assertThat(entregada.get("entregadaEl").asText()).isEqualTo(hoy().toString());
        assertThat(getJson(admin, "/api/empleados/" + empleadoId + "/llaves", status().isOk())).hasSize(1);

        var devuelta = postJson(admin, "/api/llaves/" + llaveId + "/devolucion", null, status().isOk());
        assertThat(devuelta.has("empleado")).isFalse();
        assertThat(getJson(admin, "/api/empleados/" + empleadoId + "/llaves", status().isOk())).isEmpty();
    }
}
