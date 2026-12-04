package com.cleaningmanager.common;

/** Se lanza cuando la peticion choca con el estado actual, p. ej. un email ya registrado. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
