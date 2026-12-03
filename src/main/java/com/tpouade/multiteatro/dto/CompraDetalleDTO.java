package com.tpouade.multiteatro.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** El resumen más las entradas con su asiento, función y ticket. */
public record CompraDetalleDTO(
        Long id,
        LocalDateTime fecha,
        String estado,
        BigDecimal total,
        Double montoTotal,
        UsuarioResumenDTO usuario,
        String titularNombre,
        String titularDni,
        String titularEmail,
        String titularTelefono,
        String titularLocalidad,
        String metodoPago,
        String pagoLabel,
        String comprobanteNombre,
        String comprobanteUrl,
        int cantidadEntradas,
        String obraTitulo,
        Long obraId,
        String obraImagenUrl,
        String obraAficheUrl,
        String obraGenero,
        LocalDateTime funcionFechaHora,
        String teatroNombre,
        String salaNombre,
        List<String> butacas,
        String codigo,
        List<EntradaDetalleDTO> entradas) {

    public CompraDetalleDTO(CompraResumenDTO resumen, List<EntradaDetalleDTO> entradas) {
        this(
                resumen.id(),
                resumen.fecha(),
                resumen.estado(),
                resumen.total(),
                resumen.montoTotal(),
                resumen.usuario(),
                resumen.titularNombre(),
                resumen.titularDni(),
                resumen.titularEmail(),
                resumen.titularTelefono(),
                resumen.titularLocalidad(),
                resumen.metodoPago(),
                resumen.pagoLabel(),
                resumen.comprobanteNombre(),
                resumen.comprobanteUrl(),
                resumen.cantidadEntradas(),
                resumen.obraTitulo(),
                resumen.obraId(),
                resumen.obraImagenUrl(),
                resumen.obraAficheUrl(),
                resumen.obraGenero(),
                resumen.funcionFechaHora(),
                resumen.teatroNombre(),
                resumen.salaNombre(),
                resumen.butacas(),
                resumen.codigo(),
                entradas);
    }
}
