package com.cleaningmanager.jornada.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record IncidenciaRequest(@NotBlank(message = "Describe la incidencia") @Size(max = 2000) String descripcion) {
}
