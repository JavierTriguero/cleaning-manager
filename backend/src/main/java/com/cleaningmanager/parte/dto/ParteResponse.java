package com.cleaningmanager.parte.dto;

import com.cleaningmanager.cliente.dto.ClienteRef;
import com.cleaningmanager.empleado.dto.EmpleadoRef;
import com.cleaningmanager.parte.EstadoParte;
import com.cleaningmanager.parte.Parte;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * @param recurrente true si sale de un contrato; false si es un trabajo puntual
 * @param fotos      ids de las fotos adjuntas (se descargan en /api/fotos/{id})
 */
public record ParteResponse(
        Long id,
        LocalDate fecha,
        ClienteRef cliente,
        EmpleadoRef empleado,
        boolean recurrente,
        String descripcion,
        LocalTime horaPrevista,
        Integer duracionMinutos,
        EstadoParte estado,
        LocalTime horaInicioReal,
        LocalTime horaFinReal,
        String trabajosRealizados,
        String incidencia,
        List<Long> fotos
) {

    public static ParteResponse from(Parte p, List<Long> fotos) {
        return new ParteResponse(p.getId(), p.getFecha(), ClienteRef.of(p.getCliente()), EmpleadoRef.of(p.getEmpleado()),
                p.esRecurrente(), p.getDescripcion(), p.getHoraPrevista(), p.getDuracionMinutos(), p.getEstado(),
                p.getHoraInicioReal(), p.getHoraFinReal(), p.getTrabajosRealizados(), p.getIncidencia(), fotos);
    }
}
