package com.cleaningmanager.common;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Marcas de tiempo con la misma precision que la base de datos.
 *
 * <p>{@code Instant.now()} tiene precision de nanosegundos, pero el tipo {@code timestamptz}
 * de PostgreSQL solo guarda microsegundos. Sin truncar, una entidad recien escrita devuelve
 * en memoria un valor distinto del que devolvera al releerla, y el cliente ve dos instantes
 * que no coinciden para el mismo registro.</p>
 */
public final class Timestamps {

    private Timestamps() {
    }

    public static Instant now() {
        return Instant.now().truncatedTo(ChronoUnit.MICROS);
    }
}
