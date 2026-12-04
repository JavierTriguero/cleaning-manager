package com.cleaningmanager.trabajo;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Guarda un conjunto de dias de la semana como texto: {@code MONDAY,THURSDAY}.
 *
 * <p>Una tabla aparte (linea_id, dia) seria mas "normal", pero los dias siempre se leen y
 * escriben junto con la linea y nunca se consultan sueltos, asi que una columna basta. El
 * orden de la cadena es siempre lunes a domingo, de modo que dos conjuntos iguales producen
 * el mismo texto.</p>
 */
@Converter
public class DiasSemanaConverter implements AttributeConverter<Set<DayOfWeek>, String> {

    @Override
    public String convertToDatabaseColumn(Set<DayOfWeek> dias) {
        if (dias == null || dias.isEmpty()) {
            return "";
        }
        // EnumSet itera en el orden de declaracion del enum: MONDAY..SUNDAY.
        return EnumSet.copyOf(dias).stream().map(DayOfWeek::name).collect(Collectors.joining(","));
    }

    @Override
    public Set<DayOfWeek> convertToEntityAttribute(String value) {
        if (value == null || value.isBlank()) {
            return EnumSet.noneOf(DayOfWeek.class);
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .map(DayOfWeek::valueOf)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(DayOfWeek.class)));
    }
}
