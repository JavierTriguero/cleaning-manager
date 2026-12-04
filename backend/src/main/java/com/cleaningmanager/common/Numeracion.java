package com.cleaningmanager.common;

import java.time.Year;

/**
 * Numeracion correlativa por ano para documentos: P-2026-001, P-2026-002...
 *
 * <p>Cada servicio consulta el ultimo numero emitido con el prefijo del ano y pide aqui el
 * siguiente. La columna {@code numero} es unica, asi que dos altas simultaneas que calculasen
 * el mismo numero no pueden colarse: una de las dos fallaria al guardar.</p>
 */
public final class Numeracion {

    private Numeracion() {
    }

    public static String prefijo(String serie, Year year) {
        return "%s-%d-".formatted(serie, year.getValue());
    }

    /**
     * @param prefijo          p. ej. {@code "P-2026-"}
     * @param ultimoCorrelativo el mayor correlativo emitido con ese prefijo, o null si no hay ninguno
     */
    public static String siguiente(String prefijo, Integer ultimoCorrelativo) {
        int ultimo = ultimoCorrelativo == null ? 0 : ultimoCorrelativo;
        return prefijo + "%03d".formatted(ultimo + 1);
    }
}
