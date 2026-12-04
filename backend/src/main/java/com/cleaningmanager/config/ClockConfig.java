package com.cleaningmanager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Reloj de la aplicacion, en la zona horaria de la empresa. Se inyecta en lugar de llamar a
 * {@code LocalDate.now()} para que "hoy" no dependa de la zona del servidor y para que los
 * tests puedan fijar la fecha.
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("Europe/Madrid"));
    }
}
