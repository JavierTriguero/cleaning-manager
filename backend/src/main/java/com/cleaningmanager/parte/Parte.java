package com.cleaningmanager.parte;

import com.cleaningmanager.cliente.Cliente;
import com.cleaningmanager.common.AuditedEntity;
import com.cleaningmanager.common.BusinessRuleException;
import com.cleaningmanager.empleado.Empleado;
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
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Una visita concreta a un cliente: que dia, quien va, que hay que hacer y que se hizo.
 *
 * <p>Los partes recurrentes guardan el id de la linea de contrato de la que salen
 * ({@link #contratoLineaId}); se guarda el id y no la relacion porque el parte es un registro
 * historico: si manana se cambia o se borra la linea, el parte de ayer no debe cambiar.</p>
 */
@Entity
@Table(name = "partes")
public class Parte extends AuditedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate fecha;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @Column(name = "contrato_linea_id", updatable = false)
    private Long contratoLineaId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empleado_id")
    private Empleado empleado;

    @Column(nullable = false, length = 200)
    private String descripcion;

    @Column(name = "hora_prevista")
    private LocalTime horaPrevista;

    @Column(name = "duracion_minutos")
    private Integer duracionMinutos;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoParte estado = EstadoParte.PENDIENTE;

    @Column(name = "hora_inicio_real")
    private LocalTime horaInicioReal;

    @Column(name = "hora_fin_real")
    private LocalTime horaFinReal;

    @Column(name = "trabajos_realizados", length = 2000)
    private String trabajosRealizados;

    @Column(length = 2000)
    private String incidencia;

    protected Parte() {
        // requerido por JPA
    }

    /** Parte puntual, sin contrato detras. */
    public static Parte puntual(LocalDate fecha, Cliente cliente, String descripcion) {
        Parte parte = new Parte();
        parte.fecha = fecha;
        parte.cliente = cliente;
        parte.descripcion = descripcion;
        return parte;
    }

    /** Parte generado a partir de una linea de contrato. */
    public static Parte recurrente(LocalDate fecha, Cliente cliente, Long contratoLineaId, String descripcion,
                                   LocalTime horaPrevista, int duracionMinutos, Empleado empleado) {
        Parte parte = puntual(fecha, cliente, descripcion);
        parte.contratoLineaId = contratoLineaId;
        parte.horaPrevista = horaPrevista;
        parte.duracionMinutos = duracionMinutos;
        parte.empleado = empleado;
        return parte;
    }

    public void registrarEjecucion(EstadoParte estado, LocalTime inicio, LocalTime fin,
                                   String trabajosRealizados, String incidencia) {
        if (inicio != null && fin != null && fin.isBefore(inicio)) {
            throw new BusinessRuleException("La hora de fin no puede ser anterior a la de inicio");
        }
        if (estado == EstadoParte.INCIDENCIA && incidencia == null) {
            throw new BusinessRuleException("Describe la incidencia");
        }
        this.estado = estado;
        this.horaInicioReal = inicio;
        this.horaFinReal = fin;
        this.trabajosRealizados = trabajosRealizados;
        this.incidencia = incidencia;
    }

    // --- Acciones del operario desde el movil ---------------------------------------------
    // Son transiciones con reglas propias: no se fichan partes cerrados ni cancelados.

    /** El operario llega al sitio: el parte pasa a EN_CURSO con la hora de entrada. */
    public void iniciar(LocalTime ahora) {
        if (estado != EstadoParte.PENDIENTE) {
            throw new BusinessRuleException("Este parte ya esta " + estado.name().toLowerCase().replace('_', ' '));
        }
        this.estado = EstadoParte.EN_CURSO;
        this.horaInicioReal = ahora;
    }

    /**
     * El operario termina. Si olvido pulsar "Empezar", puede indicar a que hora llego; si no
     * lo indica, la entrada queda vacia y la oficina la completa.
     */
    public void finalizar(LocalTime ahora, String trabajosRealizados, LocalTime inicioOlvidado) {
        exigirAbierto();
        if (estado == EstadoParte.PENDIENTE && inicioOlvidado != null) {
            this.horaInicioReal = inicioOlvidado;
        }
        if (horaInicioReal != null && ahora.isBefore(horaInicioReal)) {
            throw new BusinessRuleException("La hora de salida no puede ser anterior a la de entrada");
        }
        this.estado = EstadoParte.REALIZADO;
        this.horaFinReal = ahora;
        this.trabajosRealizados = trabajosRealizados;
    }

    /** Algo impide hacer el trabajo (o hacerlo entero): la oficina lo vera marcado. */
    public void reportarIncidencia(LocalTime ahora, String descripcion) {
        exigirAbierto();
        if (descripcion == null) {
            throw new BusinessRuleException("Describe la incidencia");
        }
        if (estado == EstadoParte.EN_CURSO) {
            this.horaFinReal = ahora;
        }
        this.estado = EstadoParte.INCIDENCIA;
        this.incidencia = descripcion;
    }

    private void exigirAbierto() {
        if (estado != EstadoParte.PENDIENTE && estado != EstadoParte.EN_CURSO) {
            throw new BusinessRuleException("Este parte ya esta cerrado");
        }
    }

    /** True si el parte esta asignado al empleado con esa cuenta de usuario. */
    public boolean esDe(Long userId) {
        return empleado != null && empleado.getUser() != null && empleado.getUser().getId().equals(userId);
    }

    public boolean esRecurrente() {
        return contratoLineaId != null;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Long getContratoLineaId() {
        return contratoLineaId;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public LocalTime getHoraPrevista() {
        return horaPrevista;
    }

    public void setHoraPrevista(LocalTime horaPrevista) {
        this.horaPrevista = horaPrevista;
    }

    public Integer getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(Integer duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }

    public EstadoParte getEstado() {
        return estado;
    }

    public LocalTime getHoraInicioReal() {
        return horaInicioReal;
    }

    public LocalTime getHoraFinReal() {
        return horaFinReal;
    }

    public String getTrabajosRealizados() {
        return trabajosRealizados;
    }

    public String getIncidencia() {
        return incidencia;
    }
}
