package com.cleaningmanager.presupuesto;

import com.cleaningmanager.cliente.Cliente;
import com.cleaningmanager.common.AuditedEntity;
import com.cleaningmanager.common.BusinessRuleException;
import com.cleaningmanager.trabajo.LineaTrabajoDatos;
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
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Oferta al cliente: que trabajos, con que frecuencia y por cuanto al mes. Las transiciones
 * de estado viven aqui y no en el servicio, para que sea imposible, por ejemplo, editar un
 * presupuesto ya aceptado olvidando comprobarlo en algun sitio.
 */
@Entity
@Table(name = "presupuestos")
public class Presupuesto extends AuditedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20, updatable = false)
    private String numero;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @Column(nullable = false)
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPresupuesto estado = EstadoPresupuesto.BORRADOR;

    @Column(name = "importe_mensual", nullable = false, precision = 10, scale = 2)
    private BigDecimal importeMensual;

    @Column(length = 2000)
    private String notas;

    @OneToMany(mappedBy = "presupuesto", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden")
    private List<PresupuestoLinea> lineas = new ArrayList<>();

    protected Presupuesto() {
        // requerido por JPA
    }

    public Presupuesto(String numero, Cliente cliente) {
        this.numero = numero;
        this.cliente = cliente;
    }

    /** Sustituye todos los datos editables. Falla si el presupuesto ya esta cerrado. */
    public void modificar(Cliente cliente, LocalDate fecha, BigDecimal importeMensual, String notas,
                          List<? extends LineaTrabajoDatos> nuevasLineas) {
        exigirEditable();
        this.cliente = cliente;
        this.fecha = fecha;
        this.importeMensual = importeMensual;
        this.notas = notas;
        // Las lineas de presupuesto no se referencian desde fuera, asi que se pueden
        // reemplazar enteras: orphanRemoval borra las que sobran.
        this.lineas.clear();
        for (int i = 0; i < nuevasLineas.size(); i++) {
            PresupuestoLinea linea = new PresupuestoLinea(this);
            linea.copiarDe(nuevasLineas.get(i), i);
            this.lineas.add(linea);
        }
    }

    public void marcarEnviado() {
        if (estado != EstadoPresupuesto.BORRADOR && estado != EstadoPresupuesto.ENVIADO) {
            throw new BusinessRuleException("Solo se puede enviar un presupuesto en borrador");
        }
        estado = EstadoPresupuesto.ENVIADO;
    }

    public void rechazar() {
        exigirEditable();
        estado = EstadoPresupuesto.RECHAZADO;
    }

    public void aceptar() {
        exigirEditable();
        if (lineas.isEmpty()) {
            throw new BusinessRuleException("El presupuesto no tiene ningun trabajo: no se puede aceptar");
        }
        estado = EstadoPresupuesto.ACEPTADO;
    }

    private void exigirEditable() {
        if (!estado.editable()) {
            throw new BusinessRuleException(
                    "El presupuesto %s esta %s y ya no se puede modificar".formatted(numero, estado.name().toLowerCase()));
        }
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

    public LocalDate getFecha() {
        return fecha;
    }

    public EstadoPresupuesto getEstado() {
        return estado;
    }

    public BigDecimal getImporteMensual() {
        return importeMensual;
    }

    public String getNotas() {
        return notas;
    }

    public List<PresupuestoLinea> getLineas() {
        return lineas;
    }
}
