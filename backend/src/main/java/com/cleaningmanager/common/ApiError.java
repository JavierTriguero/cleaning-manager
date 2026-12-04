package com.cleaningmanager.common;

import java.time.Instant;
import java.util.Map;

/**
 * Cuerpo unico de error de la API. El frontend puede tipar contra esta forma
 * (ver {@code frontend/src/api/types.ts}).
 *
 * @param fieldErrors errores por campo en fallos de validacion; null en el resto de casos
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
}
