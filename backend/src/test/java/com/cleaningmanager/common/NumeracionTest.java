package com.cleaningmanager.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Year;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Numeracion y normalizacion de textos")
class NumeracionTest {

    @Test
    @DisplayName("empieza en 001 y sigue el correlativo")
    void siguiente() {
        String prefijo = Numeracion.prefijo("P", Year.of(2026));
        assertThat(prefijo).isEqualTo("P-2026-");
        assertThat(Numeracion.siguiente(prefijo, null)).isEqualTo("P-2026-001");
        assertThat(Numeracion.siguiente(prefijo, 9)).isEqualTo("P-2026-010");
        assertThat(Numeracion.siguiente(prefijo, 999)).isEqualTo("P-2026-1000");
    }

    @Test
    @DisplayName("normaliza documentos y textos vacios")
    void texts() {
        assertThat(Texts.normalizeDocument(" b-12.345.678 ")).isEqualTo("B12345678");
        assertThat(Texts.normalizeDocument("  ")).isNull();
        assertThat(Texts.trimToNull("  hola ")).isEqualTo("hola");
        assertThat(Texts.trimToNull("")).isNull();
    }
}
