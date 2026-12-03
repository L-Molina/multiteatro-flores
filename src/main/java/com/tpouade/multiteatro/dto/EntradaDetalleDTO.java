package com.tpouade.multiteatro.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.tpouade.multiteatro.model.Asiento;
import com.tpouade.multiteatro.model.Entrada;
import com.tpouade.multiteatro.model.Funcion;
import com.tpouade.multiteatro.model.Obra;
import com.tpouade.multiteatro.model.Sala;
import com.tpouade.multiteatro.model.Teatro;
import com.tpouade.multiteatro.model.Ticket;
import com.tpouade.multiteatro.model.TipoAsiento;

/**
 * Una butaca vendida dentro del detalle de una compra. Se usan DTOs anidados
 * en lugar de las entidades JPA para no exponer ciclos ni relaciones lazy.
 */
public record EntradaDetalleDTO(
        Long id,
        String codigo,
        String estado,
        BigDecimal precioPagado,
        AsientoDTO asiento,
        FuncionDTO funcion,
        TicketDTO ticket) {

    public static EntradaDetalleDTO from(Entrada entrada, Ticket ticket) {
        return new EntradaDetalleDTO(
                entrada.getId(),
                entrada.getCodigo(),
                entrada.getEstado(),
                entrada.getPrecioPagado(),
                AsientoDTO.from(entrada.getAsiento()),
                FuncionDTO.from(entrada.getFuncion()),
                TicketDTO.from(ticket, entrada.getCodigo()));
    }

    public record AsientoDTO(Long id, String fila, Integer numero, TipoAsientoDTO tipoAsiento) {

        public static AsientoDTO from(Asiento asiento) {
            if (asiento == null) {
                return null;
            }
            return new AsientoDTO(
                    asiento.getId(),
                    asiento.getFila(),
                    asiento.getNumero(),
                    TipoAsientoDTO.from(asiento.getTipoAsiento()));
        }
    }

    public record TipoAsientoDTO(Long id, String nombre, Double multiplicador) {

        public static TipoAsientoDTO from(TipoAsiento tipoAsiento) {
            if (tipoAsiento == null) {
                return null;
            }
            return new TipoAsientoDTO(
                    tipoAsiento.getId(),
                    tipoAsiento.getNombre(),
                    tipoAsiento.getMultiplicador());
        }
    }

    public record FuncionDTO(
            Long id,
            LocalDateTime fechaHora,
            Double precio,
            ObraDTO obra,
            SalaDTO sala) {

        public static FuncionDTO from(Funcion funcion) {
            if (funcion == null) {
                return null;
            }
            return new FuncionDTO(
                    funcion.getId(),
                    funcion.getFechaHora(),
                    funcion.getPrecio(),
                    ObraDTO.from(funcion.getObra()),
                    SalaDTO.from(funcion.getSala()));
        }
    }

    public record ObraDTO(
            Long id,
            String titulo,
            Obra.Tipo tipo,
            String clasificacion,
            String descripcion,
            Integer duracionMinutos,
            String imagenUrl,
            String aficheUrl,
            String genero) {

        public static ObraDTO from(Obra obra) {
            if (obra == null) {
                return null;
            }
            return new ObraDTO(
                    obra.getId(),
                    obra.getTitulo(),
                    obra.getTipo(),
                    obra.getClasificacion(),
                    obra.getDescripcion(),
                    obra.getDuracionMinutos(),
                    obra.getImagenUrl(),
                    obra.getAficheUrl(),
                    obra.getGenero());
        }
    }

    public record SalaDTO(Long id, String nombre, TeatroDTO teatro) {

        public static SalaDTO from(Sala sala) {
            if (sala == null) {
                return null;
            }
            return new SalaDTO(sala.getId(), sala.getNombre(), TeatroDTO.from(sala.getTeatro()));
        }
    }

    public record TeatroDTO(Long id, String nombre, String direccion) {

        public static TeatroDTO from(Teatro teatro) {
            if (teatro == null) {
                return null;
            }
            return new TeatroDTO(teatro.getId(), teatro.getNombre(), teatro.getDireccion());
        }
    }
}
