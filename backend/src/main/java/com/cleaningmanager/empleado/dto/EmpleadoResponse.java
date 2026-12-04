package com.cleaningmanager.empleado.dto;

import com.cleaningmanager.empleado.Empleado;

import java.time.Instant;
import java.time.LocalDate;

/**
 * @param username nombre de usuario de su cuenta, o null si no tiene acceso a la aplicacion
 */
public record EmpleadoResponse(
        Long id,
        String nombre,
        String apellidos,
        String nombreCompleto,
        String dni,
        String telefono,
        LocalDate fechaAlta,
        boolean activo,
        String notas,
        String username,
        boolean accesoActivo,
        Instant updatedAt
) {

    public static EmpleadoResponse from(Empleado e) {
        var user = e.getUser();
        return new EmpleadoResponse(
                e.getId(),
                e.getNombre(),
                e.getApellidos(),
                e.getNombreCompleto(),
                e.getDni(),
                e.getTelefono(),
                e.getFechaAlta(),
                e.isActivo(),
                e.getNotas(),
                user == null ? null : user.getUsername(),
                user != null && user.isEnabled(),
                e.getUpdatedAt()
        );
    }
}
