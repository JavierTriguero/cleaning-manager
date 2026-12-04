package com.cleaningmanager.cliente;

import com.cleaningmanager.common.AuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Un cliente es cada titular con CIF propio. La comunidad de vecinos y el garaje de esa misma
 * finca, si tienen CIF distinto, son dos clientes con su propia facturacion.
 *
 * <p>La factura va al administrador de fincas si lo hay; si no, a la persona de contacto
 * (normalmente el presidente o la presidenta). Ver {@link #getDestinatarioFactura()}.</p>
 */
@Entity
@Table(name = "clientes")
public class Cliente extends AuditedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String nombre;

    @Column(nullable = false, length = 20)
    private String cif;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoCliente tipo;

    @Column(nullable = false)
    private String direccion;

    @Column(name = "codigo_postal", length = 10)
    private String codigoPostal;

    @Column(nullable = false, length = 100)
    private String poblacion;

    @Column(name = "administrador_nombre", length = 150)
    private String administradorNombre;

    @Column(name = "administrador_telefono", length = 20)
    private String administradorTelefono;

    @Column(name = "administrador_email")
    private String administradorEmail;

    @Column(name = "contacto_nombre", length = 150)
    private String contactoNombre;

    @Column(name = "contacto_cargo", length = 100)
    private String contactoCargo;

    @Column(name = "contacto_telefono", length = 20)
    private String contactoTelefono;

    @Column(name = "contacto_email")
    private String contactoEmail;

    @Column(name = "instrucciones_acceso", length = 2000)
    private String instruccionesAcceso;

    @Column(name = "tiene_alarma", nullable = false)
    private boolean tieneAlarma;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(length = 2000)
    private String notas;

    protected Cliente() {
        // requerido por JPA
    }

    public Cliente(String nombre, String cif, TipoCliente tipo, String direccion, String poblacion) {
        this.nombre = nombre;
        this.cif = cif;
        this.tipo = tipo;
        this.direccion = direccion;
        this.poblacion = poblacion;
    }

    public enum DestinatarioFactura { ADMINISTRADOR, CONTACTO, SIN_DATOS }

    public DestinatarioFactura getDestinatarioFactura() {
        if (administradorNombre != null) {
            return DestinatarioFactura.ADMINISTRADOR;
        }
        return contactoNombre != null ? DestinatarioFactura.CONTACTO : DestinatarioFactura.SIN_DATOS;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCif() {
        return cif;
    }

    public void setCif(String cif) {
        this.cif = cif;
    }

    public TipoCliente getTipo() {
        return tipo;
    }

    public void setTipo(TipoCliente tipo) {
        this.tipo = tipo;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getCodigoPostal() {
        return codigoPostal;
    }

    public void setCodigoPostal(String codigoPostal) {
        this.codigoPostal = codigoPostal;
    }

    public String getPoblacion() {
        return poblacion;
    }

    public void setPoblacion(String poblacion) {
        this.poblacion = poblacion;
    }

    public String getAdministradorNombre() {
        return administradorNombre;
    }

    public void setAdministradorNombre(String administradorNombre) {
        this.administradorNombre = administradorNombre;
    }

    public String getAdministradorTelefono() {
        return administradorTelefono;
    }

    public void setAdministradorTelefono(String administradorTelefono) {
        this.administradorTelefono = administradorTelefono;
    }

    public String getAdministradorEmail() {
        return administradorEmail;
    }

    public void setAdministradorEmail(String administradorEmail) {
        this.administradorEmail = administradorEmail;
    }

    public String getContactoNombre() {
        return contactoNombre;
    }

    public void setContactoNombre(String contactoNombre) {
        this.contactoNombre = contactoNombre;
    }

    public String getContactoCargo() {
        return contactoCargo;
    }

    public void setContactoCargo(String contactoCargo) {
        this.contactoCargo = contactoCargo;
    }

    public String getContactoTelefono() {
        return contactoTelefono;
    }

    public void setContactoTelefono(String contactoTelefono) {
        this.contactoTelefono = contactoTelefono;
    }

    public String getContactoEmail() {
        return contactoEmail;
    }

    public void setContactoEmail(String contactoEmail) {
        this.contactoEmail = contactoEmail;
    }

    public String getInstruccionesAcceso() {
        return instruccionesAcceso;
    }

    public void setInstruccionesAcceso(String instruccionesAcceso) {
        this.instruccionesAcceso = instruccionesAcceso;
    }

    public boolean isTieneAlarma() {
        return tieneAlarma;
    }

    public void setTieneAlarma(boolean tieneAlarma) {
        this.tieneAlarma = tieneAlarma;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }
}
