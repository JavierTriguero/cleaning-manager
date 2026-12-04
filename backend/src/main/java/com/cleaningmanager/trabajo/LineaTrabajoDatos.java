package com.cleaningmanager.trabajo;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;

/** Lo minimo que define una linea de trabajo, venga de un formulario o de otra linea. */
public interface LineaTrabajoDatos {

    String descripcion();

    Set<DayOfWeek> dias();

    LocalTime horaInicio();

    int duracionMinutos();

    static LineaTrabajoDatos of(LineaTrabajo linea) {
        return new LineaTrabajoDatos() {
            @Override
            public String descripcion() {
                return linea.getDescripcion();
            }

            @Override
            public Set<DayOfWeek> dias() {
                return linea.getDias();
            }

            @Override
            public LocalTime horaInicio() {
                return linea.getHoraInicio();
            }

            @Override
            public int duracionMinutos() {
                return linea.getDuracionMinutos();
            }
        };
    }
}
