package com.cleaningmanager.trabajo;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;

/**
 * Linea de trabajo tal y como llega del formulario.
 *
 * @param id          id de una linea existente al editar un contrato; null para una nueva
 * @param empleadoId  operario habitual; solo se usa en contratos
 */
public record LineaTrabajoRequest(
        Long id,
        @NotBlank @Size(max = 200) String descripcion,
        @NotEmpty(message = "Indica al menos un dia") Set<DayOfWeek> dias,
        LocalTime horaInicio,
        @Min(value = 5, message = "Minimo 5 minutos") @Max(value = 720, message = "Maximo 12 horas")
        int duracionMinutos,
        Long empleadoId
) implements LineaTrabajoDatos {
}
