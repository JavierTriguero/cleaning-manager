package com.cleaningmanager.trabajo;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.MappedSuperclass;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.Set;

/**
 * Un trabajo que se repite cada semana: que se hace, que dias, a que hora y cuanto dura.
 * Lo comparten las lineas de presupuesto y las de contrato; al aceptar un presupuesto sus
 * lineas se copian al contrato, y a partir de ahi cada una evoluciona por su lado.
 */
@MappedSuperclass
public abstract class LineaTrabajo {

    @Column(nullable = false)
    private int orden;

    @Column(nullable = false, length = 200)
    private String descripcion;

    @Convert(converter = DiasSemanaConverter.class)
    @Column(nullable = false, length = 100)
    private Set<DayOfWeek> dias = EnumSet.noneOf(DayOfWeek.class);

    @Column(name = "hora_inicio")
    private LocalTime horaInicio;

    @Column(name = "duracion_minutos", nullable = false)
    private int duracionMinutos;

    protected LineaTrabajo() {
        // requerido por JPA
    }

    public void copiarDe(LineaTrabajoDatos datos, int orden) {
        this.orden = orden;
        this.descripcion = datos.descripcion().trim();
        this.dias = EnumSet.copyOf(datos.dias());
        this.horaInicio = datos.horaInicio();
        this.duracionMinutos = datos.duracionMinutos();
    }

    public boolean tocaEl(DayOfWeek dia) {
        return dias.contains(dia);
    }

    /** Minutos a la semana que supone esta linea: util para comparar con el precio. */
    public int minutosSemanales() {
        return dias.size() * duracionMinutos;
    }

    public int getOrden() {
        return orden;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Set<DayOfWeek> getDias() {
        return dias;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }
}
