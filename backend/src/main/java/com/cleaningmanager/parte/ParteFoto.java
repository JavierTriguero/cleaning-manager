package com.cleaningmanager.parte;

import com.cleaningmanager.common.Timestamps;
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

/**
 * Foto adjunta a un parte. Los bytes van en la misma fila; para listar las fotos sin
 * cargarlos se usa la proyeccion {@link ParteFotoRepository.FotoInfo}.
 */
@Entity
@Table(name = "parte_fotos")
public class ParteFoto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parte_id")
    private Parte parte;

    @Column(name = "content_type", nullable = false, length = 50)
    private String contentType;

    @Column(nullable = false)
    private int tamano;

    @Column(nullable = false)
    private byte[] datos;

    @Column(name = "subida_por")
    private Long subidaPor;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Timestamps.now();

    protected ParteFoto() {
        // requerido por JPA
    }

    public ParteFoto(Parte parte, String contentType, byte[] datos, Long subidaPor) {
        this.parte = parte;
        this.contentType = contentType;
        this.datos = datos;
        this.tamano = datos.length;
        this.subidaPor = subidaPor;
    }

    public Long getId() {
        return id;
    }

    public Parte getParte() {
        return parte;
    }

    public String getContentType() {
        return contentType;
    }

    public byte[] getDatos() {
        return datos;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
