package com.cleaningmanager.trabajo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.Set;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.THURSDAY;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("DiasSemanaConverter")
class DiasSemanaConverterTest {

    private final DiasSemanaConverter converter = new DiasSemanaConverter();

    @Test
    @DisplayName("escribe siempre de lunes a domingo, sin importar el orden de entrada")
    void ordenEstable() {
        assertThat(converter.convertToDatabaseColumn(Set.of(FRIDAY, MONDAY, THURSDAY)))
                .isEqualTo("MONDAY,THURSDAY,FRIDAY");
    }

    @Test
    @DisplayName("ida y vuelta conserva el conjunto")
    void roundTrip() {
        Set<DayOfWeek> dias = Set.of(MONDAY, FRIDAY);
        assertThat(converter.convertToEntityAttribute(converter.convertToDatabaseColumn(dias))).isEqualTo(dias);
    }

    @Test
    @DisplayName("vacio y null se tratan como ningun dia")
    void vacio() {
        assertThat(converter.convertToDatabaseColumn(Set.of())).isEmpty();
        assertThat(converter.convertToDatabaseColumn(null)).isEmpty();
        assertThat(converter.convertToEntityAttribute("")).isEmpty();
    }
}
