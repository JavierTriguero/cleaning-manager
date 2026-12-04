package com.cleaningmanager.cliente.dto;

import com.cleaningmanager.cliente.TipoCliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotBlank @Size(max = 200) String nombre,
        // Se valida la forma (letra/numeros) tras normalizar; no el digito de control.
        @NotBlank @Size(max = 20) String cif,
        @NotNull TipoCliente tipo,
        @NotBlank @Size(max = 255) String direccion,
        @Size(max = 10) String codigoPostal,
        @NotBlank @Size(max = 100) String poblacion,
        @Size(max = 150) String administradorNombre,
        @Pattern(regexp = "^$|^\\+?[0-9 ]{9,19}$", message = "Telefono no valido") String administradorTelefono,
        @Email @Size(max = 255) String administradorEmail,
        @Size(max = 150) String contactoNombre,
        @Size(max = 100) String contactoCargo,
        @Pattern(regexp = "^$|^\\+?[0-9 ]{9,19}$", message = "Telefono no valido") String contactoTelefono,
        @Email @Size(max = 255) String contactoEmail,
        @Size(max = 2000) String instruccionesAcceso,
        boolean tieneAlarma,
        boolean activo,
        @Size(max = 2000) String notas
) {
}
