package com.tpouade.multiteatro.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Habilita las tareas programadas (por ejemplo, la limpieza de sesiones
 * vencidas de {@link com.tpouade.multiteatro.security.SesionService}).
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
