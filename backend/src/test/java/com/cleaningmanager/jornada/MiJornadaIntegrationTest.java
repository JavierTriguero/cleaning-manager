package com.cleaningmanager.jornada;

import com.cleaningmanager.AbstractIntegrationTest;
import com.cleaningmanager.TestData;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultMatcher;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("La jornada del operario desde el movil")
class MiJornadaIntegrationTest extends AbstractIntegrationTest {

    /** Cabecera minima de un JPEG: basta para que pase la comprobacion de formato. */
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0x10, 'J', 'F', 'I', 'F'};

    private long clienteId;
    private String carmen;
    private long carmenId;
    private String pedro;

    @BeforeEach
    void datos() throws Exception {
        var cliente = TestData.cliente("CP Carrus", "H03444555");
        cliente.put("instruccionesAcceso", "Cuarto de limpieza al fondo del garaje");
        cliente.put("tieneAlarma", true);
        cliente.put("notas", "Moroso: no dar credito");
        clienteId = postJson(admin, "/api/clientes", cliente, status().isCreated()).get("id").asLong();

        carmenId = operario("Carmen", "carmen");
        carmen = login("carmen", "carmen-1234");
        operario("Pedro", "pedro");
        pedro = login("pedro", "pedro-1234");
    }

    private long operario(String nombre, String username) throws Exception {
        long id = postJson(admin, "/api/empleados", TestData.empleado(nombre), status().isCreated()).get("id").asLong();
        putJson(admin, "/api/empleados/" + id + "/acceso", Map.of("username", username, "password", username + "-1234"),
                status().isOk());
        return id;
    }

    private long parteHoyPara(long empleadoId) throws Exception {
        var datos = Map.<String, Object>of("fecha", hoy().toString(), "clienteId", clienteId,
                "descripcion", "Zaguan y escalera", "empleadoId", empleadoId, "horaPrevista", "08:00");
        return postJson(admin, "/api/partes", datos, status().isCreated()).get("id").asLong();
    }

    private JsonNode subirFoto(String bearer, long parteId, byte[] bytes, ResultMatcher expected) throws Exception {
        String body = mockMvc.perform(multipart("/api/partes/" + parteId + "/fotos")
                        .file(new MockMultipartFile("foto", "foto.jpg", "image/jpeg", bytes))
                        .header(HttpHeaders.AUTHORIZATION, bearer))
                .andExpect(expected)
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body);
    }

    @Test
    @DisplayName("cada operario ve solo sus partes, con el acceso pero sin los datos de oficina")
    void soloLosSuyos() throws Exception {
        parteHoyPara(carmenId);

        JsonNode suyos = getJson(carmen, "/api/mi-jornada/partes", status().isOk());
        assertThat(suyos).hasSize(1);
        JsonNode sitio = suyos.get(0).get("sitio");
        assertThat(sitio.get("instruccionesAcceso").asText()).contains("Cuarto de limpieza");
        assertThat(sitio.get("tieneAlarma").asBoolean()).isTrue();
        assertThat(sitio.has("notas")).isFalse();
        assertThat(sitio.has("administradorNombre")).isFalse();

        assertThat(getJson(pedro, "/api/mi-jornada/partes", status().isOk())).isEmpty();
    }

    @Test
    @DisplayName("ficha entrada y salida, y lo realizado queda en el parte")
    void fichar() throws Exception {
        long parteId = parteHoyPara(carmenId);

        JsonNode empezado = postJson(carmen, "/api/mi-jornada/partes/" + parteId + "/inicio", null, status().isOk());
        assertThat(empezado.get("estado").asText()).isEqualTo("EN_CURSO");
        assertThat(empezado.get("horaInicioReal").asText()).isNotBlank();

        // Pulsar dos veces "Empezar" no reescribe la hora de entrada.
        postJson(carmen, "/api/mi-jornada/partes/" + parteId + "/inicio", null, status().isBadRequest());

        JsonNode terminado = postJson(carmen, "/api/mi-jornada/partes/" + parteId + "/fin",
                Map.of("trabajosRealizados", "Zaguan, escalera y ascensor"), status().isOk());
        assertThat(terminado.get("estado").asText()).isEqualTo("REALIZADO");
        assertThat(terminado.get("horaFinReal").asText()).isNotBlank();

        // Cerrado: ya no se puede reportar nada.
        postJson(carmen, "/api/mi-jornada/partes/" + parteId + "/incidencia", Map.of("descripcion", "x"),
                status().isBadRequest());
    }

    @Test
    @DisplayName("si olvido empezar, al terminar puede indicar a que hora llego")
    void inicioOlvidado() throws Exception {
        long parteId = parteHoyPara(carmenId);
        JsonNode terminado = postJson(carmen, "/api/mi-jornada/partes/" + parteId + "/fin",
                Map.of("horaInicio", "00:00"), status().isOk());
        assertThat(terminado.get("horaInicioReal").asText()).isEqualTo("00:00:00");
    }

    @Test
    @DisplayName("no puede tocar el parte de otro, ni entrar en las rutas de oficina")
    void aislamiento() throws Exception {
        long parteId = parteHoyPara(carmenId);

        postJson(pedro, "/api/mi-jornada/partes/" + parteId + "/inicio", null, status().isNotFound());
        subirFoto(pedro, parteId, JPEG, status().isNotFound());
        getJson(pedro, "/api/partes?desde=" + hoy() + "&hasta=" + hoy(), status().isForbidden());
        // Y la oficina no tiene "jornada" propia.
        getJson(admin, "/api/mi-jornada/partes", status().isForbidden());
    }

    @Test
    @DisplayName("una incidencia exige descripcion y puede llevar fotos que ve la oficina")
    void incidenciaConFoto() throws Exception {
        long parteId = parteHoyPara(carmenId);

        postJson(carmen, "/api/mi-jornada/partes/" + parteId + "/incidencia", Map.of("descripcion", " "),
                status().isBadRequest());
        JsonNode conIncidencia = postJson(carmen, "/api/mi-jornada/partes/" + parteId + "/incidencia",
                Map.of("descripcion", "La puerta del garaje no abre"), status().isOk());
        assertThat(conIncidencia.get("estado").asText()).isEqualTo("INCIDENCIA");

        long fotoId = subirFoto(carmen, parteId, JPEG, status().isCreated()).get("id").asLong();

        JsonNode enOficina = getJson(admin, "/api/partes/" + parteId, status().isOk());
        assertThat(enOficina.get("fotos").get(0).asLong()).isEqualTo(fotoId);

        mockMvc.perform(get("/api/fotos/" + fotoId).header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "image/jpeg"))
                .andExpect(content().bytes(JPEG));
        mockMvc.perform(get("/api/fotos/" + fotoId).header(HttpHeaders.AUTHORIZATION, pedro))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("rechaza ficheros que no son imagenes aunque digan serlo")
    void soloImagenes() throws Exception {
        long parteId = parteHoyPara(carmenId);
        byte[] html = "<html><script>alert(1)</script></html>".getBytes();
        subirFoto(carmen, parteId, html, status().isBadRequest());
    }

    @Test
    @DisplayName("ve las llaves que tiene")
    void misLlaves() throws Exception {
        long llaveId = postJson(admin, "/api/clientes/" + clienteId + "/llaves", Map.of("etiqueta", "CARRUS-1"),
                status().isCreated()).get("id").asLong();
        postJson(admin, "/api/llaves/" + llaveId + "/entrega", Map.of("empleadoId", carmenId), status().isOk());

        assertThat(getJson(carmen, "/api/mi-jornada/llaves", status().isOk())).hasSize(1);
        assertThat(getJson(pedro, "/api/mi-jornada/llaves", status().isOk())).isEmpty();
    }
}
