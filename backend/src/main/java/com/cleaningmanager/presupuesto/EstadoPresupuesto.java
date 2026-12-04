package com.cleaningmanager.presupuesto;

/**
 * Ciclo de vida de un presupuesto:
 * <pre>
 *   BORRADOR -> ENVIADO -> ACEPTADO (genera el contrato)
 *                       -> RECHAZADO
 * </pre>
 * Mientras esta en BORRADOR o ENVIADO se puede modificar: es lo normal mientras se negocia.
 */
public enum EstadoPresupuesto {
    BORRADOR,
    ENVIADO,
    ACEPTADO,
    RECHAZADO;

    public boolean editable() {
        return this == BORRADOR || this == ENVIADO;
    }
}
