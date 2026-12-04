package com.cleaningmanager.contrato.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/** @param fechaFin ultimo dia en que se presta el servicio */
public record FinalizarContratoRequest(@NotNull LocalDate fechaFin) {
}
