package com.cleaningmanager.jornada.dto;

import com.cleaningmanager.cliente.Cliente;
import com.cleaningmanager.parte.EstadoParte;
import com.cleaningmanager.parte.Parte;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Un parte visto por el operario. Lleva solo lo que necesita en la calle (donde es, como se
 * entra, si hay alarma) y nada de la parte de oficina del cliente: ni facturacion, ni
 * administrador, ni notas internas.
 */
public record MiParteResponse(
        Long id,
        LocalDate fecha,
        String descripcion,
        LocalTime horaPrevista,
        Integer duracionMinutos,
        EstadoParte estado,
        LocalTime horaInicioReal,
        LocalTime horaFinReal,
        String trabajosRealizados,
        String incidencia,
        List<Long> fotos,
        Sitio sitio
) {

    public record Sitio(Long clienteId, String nombre, String direccion, String codigoPostal, String poblacion,
                        String instruccionesAcceso, boolean tieneAlarma) {

        static Sitio of(Cliente c) {
            return new Sitio(c.getId(), c.getNombre(), c.getDireccion(), c.getCodigoPostal(), c.getPoblacion(),
                    c.getInstruccionesAcceso(), c.isTieneAlarma());
        }
    }

    public static MiParteResponse from(Parte p, List<Long> fotos) {
        return new MiParteResponse(p.getId(), p.getFecha(), p.getDescripcion(), p.getHoraPrevista(),
                p.getDuracionMinutos(), p.getEstado(), p.getHoraInicioReal(), p.getHoraFinReal(),
                p.getTrabajosRealizados(), p.getIncidencia(), fotos, Sitio.of(p.getCliente()));
    }
}
