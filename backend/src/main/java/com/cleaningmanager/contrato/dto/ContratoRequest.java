package com.cleaningmanager.contrato.dto;

import com.cleaningmanager.trabajo.LineaTrabajoRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ContratoRequest(
        @NotNull Long clienteId,
        LocalDate fechaFirma,
        @NotNull LocalDate fechaInicio,
        LocalDate fechaFin,
        @NotNull @DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal importeMensual,
        @Size(max = 2000) String notas,
        @NotEmpty(message = "El contrato necesita al menos un trabajo") List<@Valid LineaTrabajoRequest> lineas
) {
}
