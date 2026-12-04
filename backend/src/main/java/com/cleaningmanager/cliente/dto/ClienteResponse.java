package com.cleaningmanager.cliente.dto;

import com.cleaningmanager.cliente.Cliente;
import com.cleaningmanager.cliente.TipoCliente;

import java.time.Instant;

public record ClienteResponse(
        Long id,
        String nombre,
        String cif,
        TipoCliente tipo,
        String direccion,
        String codigoPostal,
        String poblacion,
        String administradorNombre,
        String administradorTelefono,
        String administradorEmail,
        String contactoNombre,
        String contactoCargo,
        String contactoTelefono,
        String contactoEmail,
        Cliente.DestinatarioFactura destinatarioFactura,
        String instruccionesAcceso,
        boolean tieneAlarma,
        boolean activo,
        String notas,
        Instant updatedAt
) {

    public static ClienteResponse from(Cliente c) {
        return new ClienteResponse(
                c.getId(), c.getNombre(), c.getCif(), c.getTipo(), c.getDireccion(), c.getCodigoPostal(),
                c.getPoblacion(), c.getAdministradorNombre(), c.getAdministradorTelefono(),
                c.getAdministradorEmail(), c.getContactoNombre(), c.getContactoCargo(),
                c.getContactoTelefono(), c.getContactoEmail(), c.getDestinatarioFactura(),
                c.getInstruccionesAcceso(), c.isTieneAlarma(), c.isActivo(), c.getNotas(), c.getUpdatedAt());
    }
}
