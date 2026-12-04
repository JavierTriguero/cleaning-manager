package com.cleaningmanager.cliente.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LlaveRequest(
        @NotBlank @Size(max = 50) String etiqueta,
        @Size(max = 200) String descripcion
) {
}
