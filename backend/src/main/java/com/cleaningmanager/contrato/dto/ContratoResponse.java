package com.cleaningmanager.contrato.dto;

import com.cleaningmanager.cliente.dto.ClienteRef;
import com.cleaningmanager.contrato.Contrato;
import com.cleaningmanager.contrato.EstadoContrato;
import com.cleaningmanager.empleado.dto.EmpleadoRef;
import com.cleaningmanager.trabajo.LineaTrabajoResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** @param lineas null en los listados, para no cargar las lineas de todos los contratos */
public record ContratoResponse(
        Long id,
        String numero,
        ClienteRef cliente,
        Long presupuestoId,
        String presupuestoNumero,
        LocalDate fechaFirma,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        EstadoContrato estado,
        BigDecimal importeMensual,
        String notas,
        List<LineaTrabajoResponse> lineas
) {

    public static ContratoResponse summary(Contrato c) {
        return build(c, null);
    }

    public static ContratoResponse detail(Contrato c) {
        return build(c, c.getLineas().stream()
                .map(l -> LineaTrabajoResponse.from(l.getId(), l, EmpleadoRef.of(l.getEmpleado())))
                .toList());
    }

    private static ContratoResponse build(Contrato c, List<LineaTrabajoResponse> lineas) {
        var p = c.getPresupuesto();
        return new ContratoResponse(c.getId(), c.getNumero(), ClienteRef.of(c.getCliente()),
                p == null ? null : p.getId(), p == null ? null : p.getNumero(),
                c.getFechaFirma(), c.getFechaInicio(), c.getFechaFin(), c.getEstado(), c.getImporteMensual(),
                c.getNotas(), lineas);
    }
}
