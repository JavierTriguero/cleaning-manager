package com.cleaningmanager.presupuesto;

import com.cleaningmanager.trabajo.LineaTrabajo;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "presupuesto_lineas")
public class PresupuestoLinea extends LineaTrabajo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "presupuesto_id")
    private Presupuesto presupuesto;

    protected PresupuestoLinea() {
        // requerido por JPA
    }

    PresupuestoLinea(Presupuesto presupuesto) {
        this.presupuesto = presupuesto;
    }

    public Long getId() {
        return id;
    }
}
