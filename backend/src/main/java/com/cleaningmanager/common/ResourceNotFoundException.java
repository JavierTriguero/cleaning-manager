package com.cleaningmanager.common;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException of(String resource, Object id) {
        return new ResourceNotFoundException("No se ha encontrado %s con id %s".formatted(resource, id));
    }
}
