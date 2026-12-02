package com.tpouade.multiteatro.dto;

import java.time.LocalDateTime;

import com.tpouade.multiteatro.model.Entrada;
import com.tpouade.multiteatro.model.Ticket;

/**
 * Resultado de validar una entrada en la puerta.
 *
 * El estado exitoso es VALIDA; los rechazos de negocio (entrada usada o
 * cancelada) viajan como 409 con un codigo estable para que la UI no dependa
 * del texto del mensaje.
 */
public record ValidacionTicketDTO(
        String codigo,
        String estado,
        String mensaje,
        Long entradaId,
        Long ticketId,
        String obraTitulo,
        LocalDateTime funcionFechaHora,
        String teatroNombre,
        String salaNombre,
        String butacaFila,
        Integer butacaNumero,
        String titularNombre,
        LocalDateTime usadaEn) {

    public static ValidacionTicketDTO valida(Entrada entrada, Ticket ticket, String mensaje) {
        var funcion = entrada.getFuncion();
        var obra = funcion != null ? funcion.getObra() : null;
        var sala = funcion != null ? funcion.getSala() : null;
        var teatro = sala != null ? sala.getTeatro() : null;
        var asiento = entrada.getAsiento();
        var compra = entrada.getCompra();

        String obraTitulo = ticket != null && ticket.getObraTitulo() != null
                ? ticket.getObraTitulo()
                : obra != null ? obra.getTitulo() : null;
        LocalDateTime funcionFechaHora = ticket != null && ticket.getFuncionFechaHora() != null
                ? ticket.getFuncionFechaHora()
                : funcion != null ? funcion.getFechaHora() : null;
        String teatroNombre = ticket != null && ticket.getTeatroNombre() != null
                ? ticket.getTeatroNombre()
                : teatro != null ? teatro.getNombre() : null;
        String salaNombre = ticket != null && ticket.getSalaNombre() != null
                ? ticket.getSalaNombre()
                : sala != null ? sala.getNombre() : null;
        String butacaFila = ticket != null && ticket.getButacaFila() != null
                ? ticket.getButacaFila()
                : asiento != null ? asiento.getFila() : null;
        Integer butacaNumero = ticket != null && ticket.getButacaNumero() != null
                ? ticket.getButacaNumero()
                : asiento != null ? asiento.getNumero() : null;
        String titularNombre = compra != null ? compra.getTitularNombre() : null;

        return new ValidacionTicketDTO(
                entrada.getCodigo(),
                "VALIDA",
                mensaje,
                entrada.getId(),
                ticket != null ? ticket.getId() : null,
                obraTitulo,
                funcionFechaHora,
                teatroNombre,
                salaNombre,
                butacaFila,
                butacaNumero,
                titularNombre,
                entrada.getUsadaEn());
    }
}
