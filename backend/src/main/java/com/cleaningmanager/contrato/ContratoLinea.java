package com.cleaningmanager.contrato;

import com.cleaningmanager.empleado.Empleado;
import com.cleaningmanager.trabajo.LineaTrabajo;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Trabajo recurrente de un contrato, con el operario que lo hace habitualmente. */
@Entity
@Table(name = "contrato_lineas")
public class ContratoLinea extends LineaTrabajo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contrato_id")
    private Contrato contrato;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empleado_id")
    private Empleado empleado;

    protected ContratoLinea() {
        // requerido por JPA
    }

    ContratoLinea(Contrato contrato) {
        this.contrato = contrato;
    }

    public Long getId() {
        return id;
    }

    public Contrato getContrato() {
        return contrato;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
    }
}
