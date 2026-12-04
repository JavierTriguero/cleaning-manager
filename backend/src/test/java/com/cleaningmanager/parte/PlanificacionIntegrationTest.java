package com.cleaningmanager.parte;

import com.cleaningmanager.AbstractIntegrationTest;
import com.cleaningmanager.TestData;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Planificacion de partes a partir de los contratos")
class PlanificacionIntegrationTest extends AbstractIntegrationTest {

    /** Lunes de la semana que viene: siempre en el futuro, para que "desde hoy" lo incluya. */
    private final LocalDate lunes = hoy().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
    private final LocalDate domingo = lunes.plusDays(6);

    private long clienteId;
    private long operariaId;

    @BeforeEach
    void datos() throws Exception {
        clienteId = postJson(admin, "/api/clientes", TestData.cliente("CP Altabix", "H03222333"), status().isCreated())
                .get("id").asLong();
        operariaId = postJson(admin, "/api/empleados", TestData.empleado("Carmen"), status().isCreated())
                .get("id").asLong();
    }

    private long contratoLunesYJueves() throws Exception {
        var lineas = List.of(
                TestData.linea("Zaguan", List.of("MONDAY", "THURSDAY"), LocalTime.of(8, 0), operariaId),
                TestData.linea("Garaje", List.of("FRIDAY"), LocalTime.of(10, 0), null));
        return postJson(admin, "/api/contratos", TestData.contrato(clienteId, hoy(), lineas), status().isCreated())
                .get("id").asLong();
    }

    private int generar(LocalDate desde, LocalDate hasta) throws Exception {
        return postJson(admin, "/api/partes/generacion", Map.of("desde", desde.toString(), "hasta", hasta.toString()),
                status().isOk()).get("creados").asInt();
    }

    private JsonNode partesDeLaSemana() throws Exception {
        return getJson(admin, "/api/partes?desde=" + lunes + "&hasta=" + domingo, status().isOk());
    }

    @Test
    @DisplayName("crea un parte por linea y dia que toca, con su hora y su operaria")
    void generaLaSemana() throws Exception {
        contratoLunesYJueves();

        assertThat(generar(lunes, domingo)).isEqualTo(3);

        JsonNode partes = partesDeLaSemana();
        assertThat(partes).hasSize(3);
        JsonNode primero = partes.get(0);
        assertThat(primero.get("fecha").asText()).isEqualTo(lunes.toString());
        assertThat(primero.get("descripcion").asText()).isEqualTo("Zaguan");
        assertThat(primero.get("horaPrevista").asText()).isEqualTo("08:00:00");
        assertThat(primero.get("empleado").get("id").asLong()).isEqualTo(operariaId);
        assertThat(primero.get("estado").asText()).isEqualTo("PENDIENTE");
        assertThat(primero.get("recurrente").asBoolean()).isTrue();
        // El garaje no tiene operario habitual: queda sin asignar.
        assertThat(partes.get(2).has("empleado")).isFalse();
    }

    @Test
    @DisplayName("generar otra vez no duplica, ni recrea un parte cancelado")
    void idempotente() throws Exception {
        contratoLunesYJueves();
        generar(lunes, domingo);

        JsonNode parte = partesDeLaSemana().get(0);
        var cancelado = Map.of("fecha", parte.get("fecha").asText(), "clienteId", clienteId,
                "descripcion", "Zaguan", "estado", "CANCELADO");
        putJson(admin, "/api/partes/" + parte.get("id").asLong(), cancelado, status().isOk());

        assertThat(generar(lunes, domingo)).isZero();
        assertThat(partesDeLaSemana()).hasSize(3);
    }

    @Test
    @DisplayName("al cambiar los dias del contrato se rehacen los partes pendientes")
    void editarContratoReplanifica() throws Exception {
        long contratoId = contratoLunesYJueves();
        generar(lunes, domingo);

        // El primer parte ya se ha hecho: debe sobrevivir al cambio.
        JsonNode hecho = partesDeLaSemana().get(0);
        var realizado = Map.of("fecha", hecho.get("fecha").asText(), "clienteId", clienteId,
                "descripcion", "Zaguan", "estado", "REALIZADO", "horaInicioReal", "08:05", "horaFinReal", "09:00");
        putJson(admin, "/api/partes/" + hecho.get("id").asLong(), realizado, status().isOk());

        // El zaguan pasa de lunes y jueves a lunes y miercoles, y desaparece el garaje.
        JsonNode contrato = getJson(admin, "/api/contratos/" + contratoId, status().isOk());
        var zaguan = TestData.linea("Zaguan", List.of("MONDAY", "WEDNESDAY"), LocalTime.of(8, 0), operariaId);
        zaguan.put("id", contrato.get("lineas").get(0).get("id").asLong());
        var lineas = new ArrayList<Map<String, Object>>();
        lineas.add(zaguan);
        putJson(admin, "/api/contratos/" + contratoId, TestData.contrato(clienteId, hoy(), lineas), status().isOk());

        JsonNode partes = partesDeLaSemana();
        assertThat(partes).extracting(p -> p.get("fecha").asText() + " " + p.get("estado").asText())
                .containsExactly(lunes + " REALIZADO", lunes.plusDays(2) + " PENDIENTE");
    }

    @Test
    @DisplayName("finalizar el contrato borra los partes pendientes posteriores")
    void finalizar() throws Exception {
        long contratoId = contratoLunesYJueves();
        generar(lunes, domingo);

        postJson(admin, "/api/contratos/" + contratoId + "/finalizacion",
                Map.of("fechaFin", lunes.plusDays(1).toString()), status().isOk());

        assertThat(partesDeLaSemana()).hasSize(1);
        assertThat(generar(lunes, domingo)).isZero();
    }

    @Test
    @DisplayName("una operaria de baja no recibe partes nuevos")
    void operariaDeBaja() throws Exception {
        contratoLunesYJueves();
        var baja = TestData.empleado("Carmen");
        baja.put("activo", false);
        putJson(admin, "/api/empleados/" + operariaId, baja, status().isOk());

        generar(lunes, domingo);

        assertThat(partesDeLaSemana()).allSatisfy(p -> assertThat(p.has("empleado")).isFalse());
    }

    @Test
    @DisplayName("un parte puntual se crea a mano y una incidencia exige descripcion")
    void puntual() throws Exception {
        var datos = Map.<String, Object>of("fecha", lunes.toString(), "clienteId", clienteId,
                "descripcion", "Limpieza fin de obra", "empleadoId", operariaId, "duracionMinutos", 240);
        JsonNode parte = postJson(admin, "/api/partes", datos, status().isCreated());
        assertThat(parte.get("recurrente").asBoolean()).isFalse();

        var incidencia = Map.of("fecha", lunes.toString(), "clienteId", clienteId,
                "descripcion", "Limpieza fin de obra", "estado", "INCIDENCIA");
        putJson(admin, "/api/partes/" + parte.get("id").asLong(), incidencia, status().isBadRequest());
    }

    @Test
    @DisplayName("no deja generar mas de tres meses de una vez")
    void rangoMaximo() throws Exception {
        postJson(admin, "/api/partes/generacion",
                Map.of("desde", lunes.toString(), "hasta", lunes.plusYears(1).toString()), status().isBadRequest());
    }
}
