package com.tpouade.multiteatro.dto;

import com.tpouade.multiteatro.model.Usuario;

/** Datos públicos del usuario de una compra. Nunca incluye passwordHash. */
public record UsuarioResumenDTO(Long id, String nombre, String email, Usuario.Rol rol) {

    public static UsuarioResumenDTO from(Usuario usuario) {
        if (usuario == null) {
            return null;
        }
        return new UsuarioResumenDTO(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getRol());
    }
}
