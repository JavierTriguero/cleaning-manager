package com.cleaningmanager.common;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PreUpdate;

import java.time.Instant;

/** Marcas de creacion y ultima modificacion, comunes a las entidades editables. */
@MappedSuperclass
public abstract class AuditedEntity {

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Timestamps.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Timestamps.now();

    @PreUpdate
    void touch() {
        this.updatedAt = Timestamps.now();
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
