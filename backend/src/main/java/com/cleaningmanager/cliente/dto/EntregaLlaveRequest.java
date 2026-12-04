package com.cleaningmanager.cliente.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/** @param fecha dia de la entrega; si no se indica, hoy */
public record EntregaLlaveRequest(@NotNull Long empleadoId, LocalDate fecha) {
}
