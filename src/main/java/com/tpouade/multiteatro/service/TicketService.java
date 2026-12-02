package com.tpouade.multiteatro.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tpouade.multiteatro.dto.ValidacionTicketDTO;
import com.tpouade.multiteatro.exception.ConflictoException;
import com.tpouade.multiteatro.exception.RecursoNoEncontradoException;
import com.tpouade.multiteatro.exception.SolicitudInvalidaException;
import com.tpouade.multiteatro.model.Entrada;
import com.tpouade.multiteatro.model.Ticket;
import com.tpouade.multiteatro.model.Usuario;
import com.tpouade.multiteatro.repository.EntradaRepository;
import com.tpouade.multiteatro.repository.TicketRepository;

@Service
public class TicketService {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final TicketRepository ticketRepository;
    private final EntradaRepository entradaRepository;

    public TicketService(TicketRepository ticketRepository, EntradaRepository entradaRepository) {
        this.ticketRepository = ticketRepository;
        this.entradaRepository = entradaRepository;
    }

    @Transactional
    public List<Ticket> crearTickets(List<DatosTicket> datos) {
        if (datos == null || datos.isEmpty()) {
            return List.of();
        }
        List<Long> entradaIds = new ArrayList<>();
        for (DatosTicket d : datos) {
            entradaIds.add(d.entradaId());
        }
        var entradas = entradaRepository.findAllById(entradaIds);

        LocalDateTime emision = LocalDateTime.now();
        List<Ticket> tickets = new ArrayList<>();
        for (DatosTicket d : datos) {
            Ticket t = new Ticket();
            t.setCodigo(d.codigo());
            t.setFechaEmision(emision);
            entradas.stream()
                    .filter(e -> e.getId().equals(d.entradaId()))
                    .findFirst()
                    .ifPresent(t::setEntrada);
            t.setObraTitulo(d.obraTitulo());
            t.setObraClasificacion(d.obraClasificacion());
            t.setFuncionFechaHora(d.funcionFechaHora());
            t.setTeatroNombre(d.teatroNombre());
            t.setSalaNombre(d.salaNombre());
            t.setButacaFila(d.butacaFila());
            t.setButacaNumero(d.butacaNumero());
            t.setPrecioPagado(d.precioPagado());
            tickets.add(t);
        }
        return ticketRepository.saveAllAndFlush(tickets);
    }

    public List<Ticket> findAll() {
        return ticketRepository.findAll();
    }

    public List<Ticket> findByUsuario(Usuario usuario) {
        return ticketRepository.findByEntrada_Compra_Usuario_IdOrderByFechaEmisionDesc(usuario.getId());
    }

    /**
     * Valida una entrada para el control de acceso.
     *
     * - Si no existe, 404 ENTRADA_NO_ENCONTRADA (nunca un 500).
     * - Si esta cancelada o ya se uso, 409 con un codigo estable.
     * - Si es valida, la marca USADA y registra usada_en en la misma
     *   transaccion. El lock pesimista evita que dos escaneos simultaneos
     *   acepten la misma entrada.
     */
    @Transactional
    public ValidacionTicketDTO validarCodigo(String codigoIngresado) {
        String codigo = codigoIngresado == null
                ? ""
                : codigoIngresado.trim().toUpperCase(Locale.ROOT);
        if (codigo.isEmpty()) {
            throw new SolicitudInvalidaException("Ingresá el código de la entrada.");
        }

        Entrada entrada = entradaRepository.findByCodigoForUpdate(codigo)
                .or(() -> entradaRepository.findByCodigoLegadoForUpdate(codigo))
                .orElse(null);

        // Compatibilidad extra: un ticket viejo cuyo codigo no coincidia con
        // el de su entrada (seed anterior) sigue siendo validable.
        if (entrada == null) {
            Ticket ticket = ticketRepository.findByCodigoForUpdate(codigo).orElse(null);
            if (ticket != null && ticket.getEntrada() != null) {
                entrada = entradaRepository
                        .findByCodigoForUpdate(ticket.getEntrada().getCodigo())
                        .orElse(ticket.getEntrada());
            }
        }

        if (entrada == null) {
            throw new RecursoNoEncontradoException(
                    "ENTRADA_NO_ENCONTRADA",
                    "No existe una entrada con ese código.");
        }

        if ("CANCELADA".equalsIgnoreCase(entrada.getEstado())) {
            throw new ConflictoException(
                    "ENTRADA_CANCELADA",
                    "La entrada está cancelada y no permite el ingreso.");
        }

        if ("USADA".equalsIgnoreCase(entrada.getEstado()) || entrada.getUsadaEn() != null) {
            String detalle = entrada.getUsadaEn() != null
                    ? " el " + FORMATO_FECHA.format(entrada.getUsadaEn())
                    : "";
            throw new ConflictoException(
                    "ENTRADA_YA_USADA",
                    "La entrada ya fue utilizada" + detalle + ".");
        }

        entrada.setEstado("USADA");
        entrada.setUsadaEn(LocalDateTime.now());
        Entrada usada = entradaRepository.saveAndFlush(entrada);
        Ticket ticket = ticketRepository.findByEntrada_Id(usada.getId()).orElse(null);
        return ValidacionTicketDTO.valida(usada, ticket, "Entrada válida. Ingreso autorizado.");
    }
}
