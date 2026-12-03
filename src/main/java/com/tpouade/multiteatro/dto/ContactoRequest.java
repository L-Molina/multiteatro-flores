package com.tpouade.multiteatro.dto;

/** Cuerpo de POST /api/contacto. Público: no exige sesión. */
public record ContactoRequest(String nombre, String email, String motivo, String mensaje) {
}
