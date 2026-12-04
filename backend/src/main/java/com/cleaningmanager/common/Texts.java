package com.cleaningmanager.common;

import java.util.Locale;

/** Normalizacion de los textos que llegan de los formularios. */
public final class Texts {

    private Texts() {
    }

    /** Quita espacios en los extremos y convierte la cadena vacia en null. */
    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /**
     * Deja un documento (CIF, NIF, DNI) en su forma canonica: mayusculas y sin espacios,
     * guiones ni puntos. "b-12.345.678" y "B12345678" son el mismo CIF.
     */
    public static String normalizeDocument(String value) {
        String trimmed = trimToNull(value);
        return trimmed == null ? null : trimmed.replaceAll("[\\s.\\-]", "").toUpperCase(Locale.ROOT);
    }
}
