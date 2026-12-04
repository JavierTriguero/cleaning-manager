package com.cleaningmanager.common;

/**
 * La peticion esta bien formada pero choca con una regla del negocio: aceptar un presupuesto
 * ya rechazado, generar partes para un rango de un ano, etc. Se traduce a 400.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
