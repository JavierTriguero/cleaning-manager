package com.cleaningmanager.parte;

/**
 * Estado de un parte de trabajo.
 * <ul>
 *   <li>PENDIENTE: planificado, aun no empezado.</li>
 *   <li>EN_CURSO: el operario esta en el sitio.</li>
 *   <li>REALIZADO: terminado; es lo que aparece firmado en la hoja de firmas.</li>
 *   <li>INCIDENCIA: no se pudo hacer o se hizo con algun problema (sin acceso, falta material...).</li>
 *   <li>CANCELADO: no se hace (festivo, lo pide el cliente...). Se conserva para que generar
 *       los partes otra vez no lo vuelva a crear.</li>
 * </ul>
 */
public enum EstadoParte {
    PENDIENTE,
    EN_CURSO,
    REALIZADO,
    INCIDENCIA,
    CANCELADO
}
