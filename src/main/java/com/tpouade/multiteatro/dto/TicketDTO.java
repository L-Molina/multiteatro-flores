package com.tpouade.multiteatro.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.tpouade.multiteatro.model.Ticket;

/**
 * Comprobante de una entrada. Incluye el snapshot comercial guardado al
 * momento de la compra para que no cambie si después se edita la obra.
 */
public record TicketDTO(
        Long id,
        String codigo,
        LocalDateTime fechaEmision,
        String entradaCodigo,
        String obraTitulo,
        String obraClasificacion,
        LocalDateTime funcionFechaHora,
        String teatroNombre,
        String salaNombre,
        String butacaFila,
        Integer butacaNumero,
        BigDecimal precioPagado) {

    /**
     * @param entradaCodigo se pasa desde la Entrada que ya viene cargada; así
     *                      evitamos inicializar el proxy lazy de Ticket.entrada.
     */
    public static TicketDTO from(Ticket ticket, String entradaCodigo) {
        if (ticket == null) {
            return null;
        }
        return new TicketDTO(
                ticket.getId(),
                ticket.getCodigo(),
                ticket.getFechaEmision(),
                entradaCodigo,
                ticket.getObraTitulo(),
                ticket.getObraClasificacion(),
                ticket.getFuncionFechaHora(),
                ticket.getTeatroNombre(),
                ticket.getSalaNombre(),
                ticket.getButacaFila(),
                ticket.getButacaNumero(),
                ticket.getPrecioPagado());
    }
}
