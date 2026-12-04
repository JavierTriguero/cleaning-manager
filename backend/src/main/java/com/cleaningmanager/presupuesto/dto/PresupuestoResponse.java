package com.cleaningmanager.presupuesto.dto;

import com.cleaningmanager.cliente.dto.ClienteRef;
import com.cleaningmanager.presupuesto.EstadoPresupuesto;
import com.cleaningmanager.presupuesto.Presupuesto;
import com.cleaningmanager.trabajo.LineaTrabajoResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * @param contratoId contrato generado al aceptarlo, si lo hay
 * @param lineas     null en los listados
 */
public record PresupuestoResponse(
        Long id,
        String numero,
        ClienteRef cliente,
        LocalDate fecha,
        EstadoPresupuesto estado,
        boolean editable,
        BigDecimal importeMensual,
        String notas,
        Long contratoId,
        List<LineaTrabajoResponse> lineas
) {

    public static PresupuestoResponse summary(Presupuesto p) {
        return build(p, null, null);
    }

    public static PresupuestoResponse detail(Presupuesto p, Long contratoId) {
        return build(p, contratoId, p.getLineas().stream()
                .map(l -> LineaTrabajoResponse.from(l.getId(), l, null))
                .toList());
    }

    private static PresupuestoResponse build(Presupuesto p, Long contratoId, List<LineaTrabajoResponse> lineas) {
        return new PresupuestoResponse(p.getId(), p.getNumero(), ClienteRef.of(p.getCliente()), p.getFecha(),
                p.getEstado(), p.getEstado().editable(), p.getImporteMensual(), p.getNotas(), contratoId, lineas);
    }
}
