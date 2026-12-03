package com.tpouade.multiteatro.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tpouade.multiteatro.dto.ContactoRequest;
import com.tpouade.multiteatro.dto.ContactoRespuestaDTO;
import com.tpouade.multiteatro.service.ContactoService;

/**
 * Formulario público de contacto del sitio.
 *
 * POST /api/contacto { nombre, email, motivo, mensaje }
 */
@RestController
@RequestMapping("api/contacto")
public class ContactoController {

    private final ContactoService contactoService;

    public ContactoController(ContactoService contactoService) {
        this.contactoService = contactoService;
    }

    @PostMapping
    public ContactoRespuestaDTO enviar(@RequestBody(required = false) ContactoRequest body) {
        return contactoService.enviar(body);
    }
}
