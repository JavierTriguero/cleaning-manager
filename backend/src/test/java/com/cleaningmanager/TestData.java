package com.cleaningmanager;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Cuerpos de peticion de ejemplo. Son mapas y no los records de los DTO para que los tests
 * comprueben el contrato JSON tal y como lo envia el frontend.
 */
public final class TestData {

    private TestData() {
    }

    public static Map<String, Object> cliente(String nombre, String cif) {
        Map<String, Object> body = new HashMap<>();
        body.put("nombre", nombre);
        body.put("cif", cif);
        body.put("tipo", "COMUNIDAD");
        body.put("direccion", "Calle Mayor 1");
        body.put("poblacion", "Elche");
        body.put("administradorNombre", "Fincas Ilicitanas");
        body.put("activo", true);
        return body;
    }

    public static Map<String, Object> empleado(String nombre) {
        Map<String, Object> body = new HashMap<>();
        body.put("nombre", nombre);
        body.put("apellidos", "Garcia Lopez");
        body.put("telefono", "600123123");
        body.put("fechaAlta", "2026-01-01");
        body.put("activo", true);
        return body;
    }

    public static Map<String, Object> linea(String descripcion, List<String> dias, LocalTime hora, Long empleadoId) {
        Map<String, Object> body = new HashMap<>();
        body.put("descripcion", descripcion);
        body.put("dias", dias);
        body.put("horaInicio", hora == null ? null : hora.toString());
        body.put("duracionMinutos", 60);
        body.put("empleadoId", empleadoId);
        return body;
    }

    public static Map<String, Object> presupuesto(long clienteId, List<Map<String, Object>> lineas) {
        Map<String, Object> body = new HashMap<>();
        body.put("clienteId", clienteId);
        body.put("fecha", "2026-11-15");
        body.put("importeMensual", "180.00");
        body.put("lineas", lineas);
        return body;
    }

    public static Map<String, Object> contrato(long clienteId, LocalDate inicio, List<Map<String, Object>> lineas) {
        Map<String, Object> body = new HashMap<>();
        body.put("clienteId", clienteId);
        body.put("fechaInicio", inicio.toString());
        body.put("importeMensual", "220.50");
        body.put("lineas", lineas);
        return body;
    }
}
