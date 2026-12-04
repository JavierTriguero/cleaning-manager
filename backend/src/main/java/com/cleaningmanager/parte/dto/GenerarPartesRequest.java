package com.cleaningmanager.parte.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record GenerarPartesRequest(@NotNull LocalDate desde, @NotNull LocalDate hasta) {
}
