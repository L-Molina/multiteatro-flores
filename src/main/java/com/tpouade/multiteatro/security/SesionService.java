package com.tpouade.multiteatro.security;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.tpouade.multiteatro.model.Usuario;

/**
 * Sesiones en memoria. Al bootear la app el mapa arranca vacío.
 * El token es un UUID que se devuelve en el login y se manda luego
 * en cada request como header: Authorization: Bearer <token>
 *
 * La sesión vence por inactividad (TTL deslizante): cada request válida
 * renueva el contador. La limpieza programada evita que el mapa crezca
 * con tokens que nadie vuelve a usar.
 */
@Component
public class SesionService {

    private record Sesion(Usuario usuario, Instant creadaEn, Instant ultimaActividad) {}

    private final Map<String, Sesion> sesiones = new ConcurrentHashMap<>();
    private final Duration ttl;

    public SesionService(@Value("${app.sesion.ttl-minutos:480}") long ttlMinutos) {
        this.ttl = Duration.ofMinutes(ttlMinutos);
    }

    public String crearSesion(Usuario usuario) {
        String token = UUID.randomUUID().toString();
        Instant ahora = Instant.now();
        sesiones.put(token, new Sesion(usuario, ahora, ahora));
        return token;
    }

    public Usuario obtenerUsuarioPorToken(String token) {
        if (token == null) return null;
        Sesion sesion = sesiones.get(token);
        if (sesion == null) return null;

        Instant ahora = Instant.now();
        if (sesion.ultimaActividad().plus(ttl).isBefore(ahora)) {
            sesiones.remove(token);
            return null;
        }

        // TTL deslizante: la actividad renueva el vencimiento.
        sesiones.put(token, new Sesion(sesion.usuario(), sesion.creadaEn(), ahora));
        return sesion.usuario();
    }

    public Instant expiraEn(String token) {
        if (token == null) return null;
        Sesion sesion = sesiones.get(token);
        return sesion == null ? null : sesion.ultimaActividad().plus(ttl);
    }

    public void cerrarSesion(String token) {
        if (token != null) {
            sesiones.remove(token);
        }
    }

    @Scheduled(fixedDelayString = "${app.sesion.limpiar-cada-ms:900000}")
    public void limpiarExpiradas() {
        Instant ahora = Instant.now();
        sesiones.entrySet().removeIf(e -> e.getValue().ultimaActividad().plus(ttl).isBefore(ahora));
    }
}
