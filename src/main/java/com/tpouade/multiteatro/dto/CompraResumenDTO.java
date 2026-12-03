package com.tpouade.multiteatro.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Vista compacta para el listado: describe la compra sin cargar todas las
 * entradas. Las butacas y la función se resumen con la primera entrada.
 */
public record CompraResumenDTO(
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
        String codigo) {
}
