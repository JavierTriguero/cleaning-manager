package com.cleaningmanager.presupuesto.dto;

import com.cleaningmanager.trabajo.LineaTrabajoRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Un borrador puede guardarse sin lineas; para aceptarlo hace falta al menos una. */
public record PresupuestoRequest(
        @NotNull Long clienteId,
        @NotNull LocalDate fecha,
        @NotNull @DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal importeMensual,
        @Size(max = 2000) String notas,
        @NotNull List<@Valid LineaTrabajoRequest> lineas
) {
}
