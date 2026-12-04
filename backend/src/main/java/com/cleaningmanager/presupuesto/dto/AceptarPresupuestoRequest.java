package com.cleaningmanager.presupuesto.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * @param fechaFirma  dia en que se firma el contrato (puede quedar vacio y rellenarse luego)
 * @param fechaInicio primer dia de servicio
 */
public record AceptarPresupuestoRequest(LocalDate fechaFirma, @NotNull LocalDate fechaInicio) {
}
