package com.tpouade.multiteatro.security;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

import com.tpouade.multiteatro.model.Usuario;

class SesionServiceTest {

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Ana");
        usuario.setEmail("ana@example.com");
        usuario.setRol(Usuario.Rol.CLIENTE);
        return usuario;
    }

    @Test
    void crearYRecuperarSesion() {
        SesionService service = new SesionService(5);
        Usuario usuario = usuario();

        String token = service.crearSesion(usuario);

        assertNotNull(token);
        assertSame(usuario, service.obtenerUsuarioPorToken(token));
        assertNotNull(service.expiraEn(token));
    }

    @Test
    void tokenDesconocidoONuloDevuelveNull() {
        SesionService service = new SesionService(5);

        assertNull(service.obtenerUsuarioPorToken(null));
        assertNull(service.obtenerUsuarioPorToken("no-existe"));
        assertNull(service.expiraEn("no-existe"));
    }

    @Test
    void cerrarSesionInvalidaElToken() {
        SesionService service = new SesionService(5);
        String token = service.crearSesion(usuario());

        service.cerrarSesion(token);

        assertNull(service.obtenerUsuarioPorToken(token));
        assertNull(service.expiraEn(token));
    }

    @Test
    void unaSesionVencidaSeDescarta() {
        // TTL negativo fuerza que cualquier sesión esté vencida al consultarla.
        SesionService service = new SesionService(-1);
        String token = service.crearSesion(usuario());

        assertNull(service.obtenerUsuarioPorToken(token));
        assertNull(service.expiraEn(token));
    }

    @Test
    void limpiarExpiradasConservaLasVigentes() {
        SesionService service = new SesionService(5);
        String token = service.crearSesion(usuario());

        service.limpiarExpiradas();

        assertNotNull(service.obtenerUsuarioPorToken(token));
    }
}
