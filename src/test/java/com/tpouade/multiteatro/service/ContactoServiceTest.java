package com.tpouade.multiteatro.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.tpouade.multiteatro.dto.ContactoRequest;
import com.tpouade.multiteatro.dto.ContactoRespuestaDTO;
import com.tpouade.multiteatro.exception.SolicitudInvalidaException;

class ContactoServiceTest {

    private NotificacionService notificacionService;
    private ContactoService contactoService;

    @BeforeEach
    void setUp() {
        notificacionService = mock(NotificacionService.class);
        contactoService = new ContactoService(notificacionService);
    }

    @Test
    void enviaConsultaValida() {
        when(notificacionService.enviarConsultaContacto(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(true);

        ContactoRespuestaDTO respuesta = contactoService.enviar(requestValido());

        assertTrue(respuesta.enviadaPorMail());
        assertTrue(respuesta.mensaje().contains("Recibimos tu consulta"));
        verify(notificacionService).enviarConsultaContacto(
                "Ana Perez",
                "ana@example.com",
                "Accesibilidad",
                "Necesito información sobre rampas en sala.");
    }

    @Test
    void aceptaConsultaCuandoMailEstaEnConsola() {
        when(notificacionService.enviarConsultaContacto(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(false);

        ContactoRespuestaDTO respuesta = contactoService.enviar(requestValido());

        assertFalse(respuesta.enviadaPorMail());
    }

    @Test
    void rechazaCamposVacios() {
        assertThrows(SolicitudInvalidaException.class,
                () -> contactoService.enviar(new ContactoRequest("", "", "Accesibilidad", "")));
    }

    @Test
    void rechazaEmailInvalido() {
        ContactoRequest request = new ContactoRequest(
                "Ana Perez", "ana@", "Accesibilidad", "Necesito información sobre rampas.");
        SolicitudInvalidaException ex = assertThrows(SolicitudInvalidaException.class,
                () -> contactoService.enviar(request));
        assertEquals("Ingresá un correo electrónico válido (ej.: nombre@dominio.com).", ex.getMessage());
    }

    @Test
    void rechazaMotivoInventado() {
        ContactoRequest request = new ContactoRequest(
                "Ana Perez", "ana@example.com", "Spam", "Necesito información sobre rampas.");
        assertThrows(SolicitudInvalidaException.class, () -> contactoService.enviar(request));
    }

    @Test
    void rechazaMensajeCorto() {
        ContactoRequest request = new ContactoRequest(
                "Ana Perez", "ana@example.com", "Accesibilidad", "Hola");
        assertThrows(SolicitudInvalidaException.class, () -> contactoService.enviar(request));
    }

    private static ContactoRequest requestValido() {
        return new ContactoRequest(
                "  Ana Perez  ",
                "Ana@Example.com",
                "Accesibilidad",
                "Necesito información sobre rampas en sala.");
    }
}
