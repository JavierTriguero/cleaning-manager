package com.cleaningmanager.cliente;

import com.cleaningmanager.common.Timestamps;
import com.cleaningmanager.empleado.Empleado;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Una llave (o mando, o tarjeta) de acceso a un cliente. Si {@link #empleado} es null, la
 * llave esta en la oficina; si no, la tiene esa persona desde {@link #entregadaEl}.
 */
@Entity
@Table(name = "llaves")
public class Llave {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @Column(nullable = false, length = 50)
    private String etiqueta;

    @Column(length = 200)
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empleado_id")
    private Empleado empleado;

    @Column(name = "entregada_el")
    private LocalDate entregadaEl;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Timestamps.now();

    protected Llave() {
        // requerido por JPA
    }

    public Llave(Cliente cliente, String etiqueta, String descripcion) {
        this.cliente = cliente;
        this.etiqueta = etiqueta;
        this.descripcion = descripcion;
    }

    public void entregarA(Empleado empleado, LocalDate fecha) {
        this.empleado = empleado;
        this.entregadaEl = fecha;
    }

    public void devolver() {
        this.empleado = null;
        this.entregadaEl = null;
    }

    public Long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public void setEtiqueta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public LocalDate getEntregadaEl() {
        return entregadaEl;
    }
}
