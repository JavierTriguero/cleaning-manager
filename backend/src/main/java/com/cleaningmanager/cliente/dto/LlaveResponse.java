package com.cleaningmanager.cliente.dto;

import com.cleaningmanager.cliente.Llave;
import com.cleaningmanager.empleado.dto.EmpleadoRef;

import java.time.LocalDate;

/** @param empleado quien la tiene, o null si esta en la oficina */
public record LlaveResponse(
        Long id,
        Long clienteId,
        String clienteNombre,
        String etiqueta,
        String descripcion,
        EmpleadoRef empleado,
        LocalDate entregadaEl
) {

    public static LlaveResponse from(Llave l) {
        return new LlaveResponse(l.getId(), l.getCliente().getId(), l.getCliente().getNombre(),
                l.getEtiqueta(), l.getDescripcion(), EmpleadoRef.of(l.getEmpleado()), l.getEntregadaEl());
    }
}
