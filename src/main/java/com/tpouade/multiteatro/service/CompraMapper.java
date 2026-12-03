package com.tpouade.multiteatro.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.tpouade.multiteatro.dto.CompraDetalleDTO;
import com.tpouade.multiteatro.dto.CompraResumenDTO;
import com.tpouade.multiteatro.dto.EntradaDetalleDTO;
import com.tpouade.multiteatro.dto.UsuarioResumenDTO;
import com.tpouade.multiteatro.model.Compra;
import com.tpouade.multiteatro.model.Entrada;
import com.tpouade.multiteatro.model.Ticket;

/** Convierte entidades JPA en los DTOs públicos de compras. */
@Component
public class CompraMapper {

    private static final Comparator<Entrada> POR_BUTACA =
            Comparator.comparing(CompraMapper::fila, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(CompraMapper::numero, Comparator.nullsLast(Comparator.naturalOrder()));

    public CompraResumenDTO toResumen(Compra compra, List<Entrada> entradas, boolean enmascararDni) {
        List<Entrada> ordenadas = ordenar(entradas);
        Entrada primera = ordenadas.isEmpty() ? null : ordenadas.get(0);

        var funcion = primera != null ? primera.getFuncion() : null;
        var obra = funcion != null ? funcion.getObra() : null;
        var sala = funcion != null ? funcion.getSala() : null;
        var teatro = sala != null ? sala.getTeatro() : null;

        String obraTitulo = obra != null ? obra.getTitulo() : null;
        Long obraId = obra != null ? obra.getId() : null;
        String obraImagenUrl = obra != null ? obra.getImagenUrl() : null;
        String obraAficheUrl = obra != null ? obra.getAficheUrl() : null;
        String obraGenero = obra != null ? obra.getGenero() : null;
        LocalDateTime funcionFechaHora = funcion != null ? funcion.getFechaHora() : null;
        String teatroNombre = teatro != null ? teatro.getNombre() : null;
        String salaNombre = sala != null ? sala.getNombre() : null;
        String codigo = primera != null ? primera.getCodigo() : null;
        List<String> butacas = ordenadas.stream()
                .map(CompraMapper::butaca)
                .filter(Objects::nonNull)
                .toList();

        return new CompraResumenDTO(
                compra.getId(),
                compra.getFecha(),
                compra.getEstado(),
                compra.getTotal(),
                compra.getMontoTotal(),
                UsuarioResumenDTO.from(compra.getUsuario()),
                compra.getTitularNombre(),
                enmascararDni ? DniMasker.enmascarar(compra.getTitularDni()) : compra.getTitularDni(),
                compra.getTitularEmail(),
                compra.getTitularTelefono(),
                compra.getTitularLocalidad(),
                compra.getMetodoPago(),
                compra.getPagoLabel(),
                compra.getComprobanteNombre(),
                compra.getComprobanteUrl(),
                ordenadas.size(),
                obraTitulo,
                obraId,
                obraImagenUrl,
                obraAficheUrl,
                obraGenero,
                funcionFechaHora,
                teatroNombre,
                salaNombre,
                butacas,
                codigo);
    }

    public CompraDetalleDTO toDetalle(Compra compra, List<Entrada> entradas,
            Map<Long, Ticket> ticketsPorEntrada, boolean enmascararDni) {
        CompraResumenDTO resumen = toResumen(compra, entradas, enmascararDni);
        List<EntradaDetalleDTO> detalleEntradas = ordenar(entradas).stream()
                .map(entrada -> EntradaDetalleDTO.from(
                        entrada, ticketsPorEntrada.get(entrada.getId())))
                .toList();
        return new CompraDetalleDTO(resumen, detalleEntradas);
    }

    private static List<Entrada> ordenar(List<Entrada> entradas) {
        if (entradas == null || entradas.isEmpty()) {
            return List.of();
        }
        return entradas.stream().sorted(POR_BUTACA).toList();
    }

    private static String fila(Entrada entrada) {
        return entrada.getAsiento() != null ? entrada.getAsiento().getFila() : null;
    }

    private static Integer numero(Entrada entrada) {
        return entrada.getAsiento() != null ? entrada.getAsiento().getNumero() : null;
    }

    private static String butaca(Entrada entrada) {
        String fila = fila(entrada);
        Integer numero = numero(entrada);
        if (fila == null && numero == null) {
            return null;
        }
        if (fila == null) {
            return String.valueOf(numero);
        }
        if (numero == null) {
            return fila;
        }
        return fila + "-" + numero;
    }
}
