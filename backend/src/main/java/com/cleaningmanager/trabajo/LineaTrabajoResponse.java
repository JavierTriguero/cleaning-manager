package com.cleaningmanager.trabajo;

import com.cleaningmanager.empleado.dto.EmpleadoRef;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;

/** @param empleado operario habitual (solo en contratos) */
public record LineaTrabajoResponse(
        Long id,
        String descripcion,
        Set<DayOfWeek> dias,
        LocalTime horaInicio,
        int duracionMinutos,
        EmpleadoRef empleado
) {

    public static LineaTrabajoResponse from(Long id, LineaTrabajo linea, EmpleadoRef empleado) {
        return new LineaTrabajoResponse(id, linea.getDescripcion(), linea.getDias(), linea.getHoraInicio(),
                linea.getDuracionMinutos(), empleado);
    }
}
