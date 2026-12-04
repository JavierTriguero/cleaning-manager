package com.cleaningmanager.contrato;

import com.cleaningmanager.cliente.Cliente;
import com.cleaningmanager.common.AuditedEntity;
import com.cleaningmanager.common.BusinessRuleException;
import com.cleaningmanager.presupuesto.Presupuesto;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Acuerdo firmado con el cliente. Suele nacer de un presupuesto aceptado, pero puede darse de
 * alta directamente (por ejemplo, al pasar a la aplicacion los contratos que ya existen).
 */
@Entity
@Table(name = "contratos")
public class Contrato extends AuditedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20, updatable = false)
    private String numero;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "presupuesto_id", updatable = false)
    private Presupuesto presupuesto;

    @Column(name = "fecha_firma")
    private LocalDate fechaFirma;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoContrato estado = EstadoContrato.ACTIVO;

    @Column(name = "importe_mensual", nullable = false, precision = 10, scale = 2)
    private BigDecimal importeMensual;

    @Column(length = 2000)
    private String notas;

    @OneToMany(mappedBy = "contrato", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden")
    private List<ContratoLinea> lineas = new ArrayList<>();

    protected Contrato() {
        // requerido por JPA
    }

    public Contrato(String numero, Cliente cliente, Presupuesto presupuesto) {
        this.numero = numero;
        this.cliente = cliente;
        this.presupuesto = presupuesto;
    }

    public ContratoLinea nuevaLinea() {
        ContratoLinea linea = new ContratoLinea(this);
        lineas.add(linea);
        return linea;
    }

    public void quitarLinea(ContratoLinea linea) {
        lineas.remove(linea);
    }

    public void setFechas(LocalDate fechaFirma, LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaFin != null && fechaFin.isBefore(fechaInicio)) {
            throw new BusinessRuleException("La fecha de fin no puede ser anterior a la de inicio");
        }
        this.fechaFirma = fechaFirma;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    /** Cierra el contrato en una fecha. Los partes posteriores dejan de generarse. */
    public void finalizar(LocalDate fechaFin) {
        if (estado == EstadoContrato.FINALIZADO) {
            throw new BusinessRuleException("El contrato " + numero + " ya esta finalizado");
        }
        setFechas(fechaFirma, fechaInicio, fechaFin);
        estado = EstadoContrato.FINALIZADO;
    }

    /** True si el contrato esta en vigor ese dia: activo y dentro de sus fechas. */
    public boolean vigenteEl(LocalDate dia) {
        return estado == EstadoContrato.ACTIVO
                && !dia.isBefore(fechaInicio)
                && (fechaFin == null || !dia.isAfter(fechaFin));
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Presupuesto getPresupuesto() {
        return presupuesto;
    }

    public LocalDate getFechaFirma() {
        return fechaFirma;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public EstadoContrato getEstado() {
        return estado;
    }

    public BigDecimal getImporteMensual() {
        return importeMensual;
    }

    public void setImporteMensual(BigDecimal importeMensual) {
        this.importeMensual = importeMensual;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    public List<ContratoLinea> getLineas() {
        return lineas;
    }
}
