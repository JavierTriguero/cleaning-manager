package com.cleaningmanager.parte.dto;

import com.cleaningmanager.parte.EstadoParte;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Alta de un parte puntual o edicion de cualquier parte desde la oficina.
 *
 * @param estado al crear se ignora: un parte nuevo siempre empieza PENDIENTE
 */
public record ParteRequest(
        @NotNull LocalDate fecha,
        @NotNull Long clienteId,
        Long empleadoId,
        @NotBlank @Size(max = 200) String descripcion,
        LocalTime horaPrevista,
        @Min(5) @Max(720) Integer duracionMinutos,
        EstadoParte estado,
        LocalTime horaInicioReal,
        LocalTime horaFinReal,
        @Size(max = 2000) String trabajosRealizados,
        @Size(max = 2000) String incidencia
) {
}
