package com.cleaningmanager.user;

/**
 * Roles de la aplicacion. Spring Security los expone como authorities con prefijo
 * {@code ROLE_}, que es lo que anade {@link #authority()}.
 *
 * <ul>
 *   <li>{@link #ADMIN}: la oficina. Acceso completo a clientes, contratos, almacen...</li>
 *   <li>{@link #OPERARIO}: el personal de limpieza. Solo ve sus propios partes de trabajo.</li>
 * </ul>
 */
public enum Role {
    ADMIN,
    OPERARIO;

    public String authority() {
        return "ROLE_" + name();
    }
}
