package com.tpouade.multiteatro.service;

import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.tpouade.multiteatro.dto.ContactoRequest;
import com.tpouade.multiteatro.dto.ContactoRespuestaDTO;
import com.tpouade.multiteatro.exception.SolicitudInvalidaException;

@Service
public class ContactoService {

    static final Set<String> MOTIVOS = Set.of(
            "Consulta sobre una compra",
            "Cambio o cancelación de función",
            "Accesibilidad",
            "Alianzas con teatros",
            "Otro");

    private static final Pattern EMAIL = Pattern.compile(
            "^[a-z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?(?:\\.[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?)+$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern NOMBRE = Pattern.compile(
            "^[a-záéíóúüñ][a-záéíóúüñ' .-]*$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private final NotificacionService notificacionService;

    public ContactoService(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    public ContactoRespuestaDTO enviar(ContactoRequest request) {
        if (request == null) {
            throw new SolicitudInvalidaException("Completá nombre, correo y mensaje para continuar.");
        }

        String nombre = recortar(colapsarEspacios(request.nombre()), 80);
        String email = recortar(colapsarEspacios(request.email()), 254).toLowerCase();
        String motivo = recortar(colapsarEspacios(request.motivo()), 80);
        String mensaje = recortar(normalizarMultilinea(request.mensaje()), 1000);

        if (nombre.isBlank() || email.isBlank() || mensaje.isBlank()) {
            throw new SolicitudInvalidaException("Completá nombre, correo y mensaje para continuar.");
        }
        if (nombre.length() < 3 || !NOMBRE.matcher(nombre).matches()
                || !nombre.matches("(?i).*[a-záéíóúüñ].*")) {
            throw new SolicitudInvalidaException("Ingresá un nombre real (solo letras, sin números ni símbolos).");
        }
        if (!EMAIL.matcher(email).matches() || email.contains("..") || email.startsWith(".")
                || email.contains(".@")) {
            throw new SolicitudInvalidaException("Ingresá un correo electrónico válido (ej.: nombre@dominio.com).");
        }
        if (motivo.isBlank() || !MOTIVOS.contains(motivo)) {
            throw new SolicitudInvalidaException("Elegí un motivo de la lista.");
        }
        if (mensaje.length() < 10) {
            throw new SolicitudInvalidaException("Contanos un poco más: el mensaje debe tener al menos 10 caracteres.");
        }

        boolean enviada = notificacionService.enviarConsultaContacto(nombre, email, motivo, mensaje);
        String texto = enviada
                ? "Recibimos tu consulta y te responderemos por correo."
                : "Recibimos tu consulta. El envío de correo está deshabilitado en este entorno; quedó registrada en el servidor.";
        return new ContactoRespuestaDTO(texto, enviada);
    }

    private static String colapsarEspacios(String valor) {
        if (valor == null) {
            return "";
        }
        return valor.replaceAll("\\s+", " ").strip();
    }

    private static String normalizarMultilinea(String valor) {
        if (valor == null) {
            return "";
        }
        return valor.replace("\r\n", "\n")
                .replace('\r', '\n')
                .replaceAll("[ \\t]+", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .strip();
    }

    private static String recortar(String valor, int max) {
        if (valor.length() <= max) {
            return valor;
        }
        return valor.substring(0, max);
    }
}
