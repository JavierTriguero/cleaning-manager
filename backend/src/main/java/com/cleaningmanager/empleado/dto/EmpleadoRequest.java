package com.cleaningmanager.empleado.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record EmpleadoRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(max = 150) String apellidos,
        @Size(max = 20) String dni,
        @NotBlank @Pattern(regexp = "^\\+?[0-9 ]{9,19}$", message = "Telefono no valido")
        String telefono,
        @NotNull LocalDate fechaAlta,
        boolean activo,
        @Size(max = 2000) String notas
) {
}
