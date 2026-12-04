package com.cleaningmanager.empleado.dto;

import com.cleaningmanager.empleado.Empleado;

/** Referencia corta a un empleado para incrustar en otras respuestas (partes, llaves...). */
public record EmpleadoRef(Long id, String nombre, String telefono) {

    public static EmpleadoRef of(Empleado e) {
        return e == null ? null : new EmpleadoRef(e.getId(), e.getNombreCompleto(), e.getTelefono());
    }
}
