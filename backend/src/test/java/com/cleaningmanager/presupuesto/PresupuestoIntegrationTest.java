package com.cleaningmanager.presupuesto;

import com.cleaningmanager.AbstractIntegrationTest;
import com.cleaningmanager.TestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Del presupuesto al contrato")
class PresupuestoIntegrationTest extends AbstractIntegrationTest {

    private long clienteId;

    @BeforeEach
    void cliente() throws Exception {
        clienteId = postJson(admin, "/api/clientes", TestData.cliente("CP Las Acacias", "H03111222"),
                status().isCreated()).get("id").asLong();
    }

    private List<Map<String, Object>> lineas() {
        return List.of(
                TestData.linea("Zaguan y ascensor", List.of("MONDAY", "THURSDAY"), LocalTime.of(8, 0), null),
                TestData.linea("Escalera completa", List.of("THURSDAY"), LocalTime.of(9, 0), null));
    }

    @Test
    @DisplayName("numera los presupuestos correlativamente dentro del ano")
    void numeracion() throws Exception {
        String anio = String.valueOf(hoy().getYear());
        var p1 = postJson(admin, "/api/presupuestos", TestData.presupuesto(clienteId, lineas()), status().isCreated());
        var p2 = postJson(admin, "/api/presupuestos", TestData.presupuesto(clienteId, List.of()), status().isCreated());

        assertThat(p1.get("numero").asText()).isEqualTo("P-" + anio + "-001");
        assertThat(p2.get("numero").asText()).isEqualTo("P-" + anio + "-002");
        assertThat(p1.get("estado").asText()).isEqualTo("BORRADOR");
        assertThat(p1.get("lineas")).hasSize(2);
        assertThat(p1.get("lineas").get(0).get("dias").get(1).asText()).isEqualTo("THURSDAY");
    }

    @Test
    @DisplayName("se negocia (enviar, modificar) y al aceptarlo crea el contrato con las mismas lineas")
    void aceptar() throws Exception {
        long id = postJson(admin, "/api/presupuestos", TestData.presupuesto(clienteId, lineas()), status().isCreated())
                .get("id").asLong();
        postJson(admin, "/api/presupuestos/" + id + "/envio", null, status().isOk());

        var modificado = TestData.presupuesto(clienteId, lineas());
        modificado.put("importeMensual", "165.00");
        assertThat(putJson(admin, "/api/presupuestos/" + id, modificado, status().isOk())
                .get("estado").asText()).isEqualTo("ENVIADO");

        var aceptado = postJson(admin, "/api/presupuestos/" + id + "/aceptacion",
                Map.of("fechaFirma", "2026-11-20", "fechaInicio", "2026-12-01"), status().isOk());
        assertThat(aceptado.get("estado").asText()).isEqualTo("ACEPTADO");
        assertThat(aceptado.get("editable").asBoolean()).isFalse();

        long contratoId = aceptado.get("contratoId").asLong();
        var contrato = getJson(admin, "/api/contratos/" + contratoId, status().isOk());
        assertThat(contrato.get("numero").asText()).startsWith("C-");
        assertThat(contrato.get("importeMensual").decimalValue()).isEqualByComparingTo("165.00");
        assertThat(contrato.get("presupuestoId").asLong()).isEqualTo(id);
        assertThat(contrato.get("lineas")).hasSize(2);
        assertThat(contrato.get("lineas").get(1).get("descripcion").asText()).isEqualTo("Escalera completa");

        // Ya aceptado: ni se edita ni se rechaza.
        putJson(admin, "/api/presupuestos/" + id, modificado, status().isBadRequest());
        postJson(admin, "/api/presupuestos/" + id + "/rechazo", null, status().isBadRequest());
    }

    @Test
    @DisplayName("no se puede aceptar un presupuesto sin trabajos")
    void aceptarVacio() throws Exception {
        long id = postJson(admin, "/api/presupuestos", TestData.presupuesto(clienteId, List.of()), status().isCreated())
                .get("id").asLong();
        postJson(admin, "/api/presupuestos/" + id + "/aceptacion", Map.of("fechaInicio", "2026-12-01"),
                status().isBadRequest());
    }

    @Test
    @DisplayName("una linea sin dias no es valida")
    void lineaSinDias() throws Exception {
        var mala = TestData.presupuesto(clienteId,
                List.of(TestData.linea("Cristales", List.of(), LocalTime.of(10, 0), null)));
        var error = postJson(admin, "/api/presupuestos", mala, status().isBadRequest());
        assertThat(error.get("fieldErrors").fieldNames().next()).isEqualTo("lineas[0].dias");
    }
}
