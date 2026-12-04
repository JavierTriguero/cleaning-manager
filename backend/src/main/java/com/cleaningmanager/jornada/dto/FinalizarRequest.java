package com.cleaningmanager.jornada.dto;

import jakarta.validation.constraints.Size;

import java.time.LocalTime;

/**
 * @param trabajosRealizados lo que se ha hecho; aparece en la hoja de firmas
 * @param horaInicio         solo si olvido pulsar "Empezar": a que hora llego
 */
public record FinalizarRequest(@Size(max = 2000) String trabajosRealizados, LocalTime horaInicio) {
}
