package com.cleaningmanager.cliente.dto;

import com.cleaningmanager.cliente.Cliente;
import com.cleaningmanager.cliente.TipoCliente;

/** Referencia corta a un cliente para listados y para incrustar en otras respuestas. */
public record ClienteRef(Long id, String nombre, String cif, TipoCliente tipo, String direccion,
                         String poblacion, boolean activo) {

    public static ClienteRef of(Cliente c) {
        return new ClienteRef(c.getId(), c.getNombre(), c.getCif(), c.getTipo(), c.getDireccion(),
                c.getPoblacion(), c.isActivo());
    }
}
