package com.tpouade.multiteatro.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.tpouade.multiteatro.dto.CompraDetalleDTO;
import com.tpouade.multiteatro.dto.CompraResumenDTO;
import com.tpouade.multiteatro.dto.EntradaDetalleDTO;
import com.tpouade.multiteatro.model.Asiento;
import com.tpouade.multiteatro.model.Compra;
import com.tpouade.multiteatro.model.Entrada;
import com.tpouade.multiteatro.model.Funcion;
import com.tpouade.multiteatro.model.Obra;
import com.tpouade.multiteatro.model.Sala;
import com.tpouade.multiteatro.model.Teatro;
import com.tpouade.multiteatro.model.Ticket;
import com.tpouade.multiteatro.model.TipoAsiento;
import com.tpouade.multiteatro.model.Usuario;

class CompraMapperTest {

    private static final LocalDateTime FUNCION = LocalDateTime.of(2026, 12, 1, 20, 0);
    private final CompraMapper mapper = new CompraMapper();

    @Test
    void resumenEnmascaraDniYDerivaButacaObraYFuncion() {
        Compra compra = compra();
        Entrada entrada = entrada(compra);

        CompraResumenDTO resumen = mapper.toResumen(compra, List.of(entrada), true);

        assertEquals(7L, resumen.id());
        assertEquals("CONFIRMADA", resumen.estado());
        assertEquals(new BigDecimal("39000.00"), resumen.total());
        assertEquals(39000.0, resumen.montoTotal());
        assertEquals(8L, resumen.usuario().id());
        assertEquals("Usuario1", resumen.usuario().nombre());
        assertEquals(Usuario.Rol.CLIENTE, resumen.usuario().rol());
        assertEquals("****3456", resumen.titularDni());
        assertEquals(1, resumen.cantidadEntradas());
        assertEquals("Toc Toc", resumen.obraTitulo());
        assertEquals("/assets/obras/toc-toc.jpg", resumen.obraImagenUrl());
        assertEquals("/assets/obras/toc-toc.jpg", resumen.obraAficheUrl());
        assertEquals("Teatro • Comedia", resumen.obraGenero());
        assertEquals(FUNCION, resumen.funcionFechaHora());
        assertEquals(List.of("B-1"), resumen.butacas());
    }

    @Test
    void detalleIncluyeEntradaAsientoFuncionYSnapshotDelTicket() {
        Compra compra = compra();
        Entrada entrada = entrada(compra);
        Ticket ticket = ticket(entrada);

        CompraDetalleDTO detalle = mapper.toDetalle(
                compra, List.of(entrada), Map.of(entrada.getId(), ticket), false);

        assertEquals("30123456", detalle.titularDni());
        assertEquals(List.of("B-1"), detalle.butacas());
        assertEquals(1, detalle.entradas().size());

        EntradaDetalleDTO item = detalle.entradas().get(0);
        assertEquals(12L, item.id());
        assertEquals("ACTIVA", item.estado());
        assertEquals("B", item.asiento().fila());
        assertEquals(1, item.asiento().numero());
        assertEquals("VIP", item.asiento().tipoAsiento().nombre());
        assertEquals(1.3, item.asiento().tipoAsiento().multiplicador());
        assertEquals("Toc Toc", item.funcion().obra().titulo());
        assertEquals(Obra.Tipo.TEATRAL, item.funcion().obra().tipo());
        assertEquals("/assets/obras/toc-toc.jpg", item.funcion().obra().imagenUrl());
        assertEquals("/assets/obras/toc-toc.jpg", item.funcion().obra().aficheUrl());
        assertEquals("Teatro • Comedia", item.funcion().obra().genero());
        assertEquals("Teatro de Las Nobles Bestias", item.funcion().sala().teatro().nombre());
        assertEquals("MTF-9F2C1A7B4E60", item.ticket().codigo());
        assertEquals("MTF-9F2C1A7B4E60", item.ticket().entradaCodigo());
        assertEquals("Sala 1", item.ticket().salaNombre());
    }

    private static Compra compra() {
        Usuario usuario = new Usuario();
        usuario.setId(8L);
        usuario.setNombre("Usuario1");
        usuario.setEmail("usuario1@example.com");
        usuario.setRol(Usuario.Rol.CLIENTE);

        Compra compra = new Compra();
        compra.setId(7L);
        compra.setFecha(LocalDateTime.of(2026, 11, 29, 21, 15));
        compra.setEstado("CONFIRMADA");
        compra.setTotal(new BigDecimal("39000.00"));
        compra.setMontoTotal(39000.0);
        compra.setUsuario(usuario);
        compra.setTitularNombre("Facundo Morales");
        compra.setTitularDni("30123456");
        compra.setTitularEmail("facundo@example.com");
        compra.setMetodoPago("transferencia");
        compra.setPagoLabel("Transferencia bancaria");
        compra.setComprobanteNombre("comprobante.pdf");
        compra.setComprobanteUrl("/compras/7/comprobante");
        return compra;
    }

    private static Entrada entrada(Compra compra) {
        TipoAsiento tipo = new TipoAsiento();
        tipo.setId(2L);
        tipo.setNombre("VIP");
        tipo.setMultiplicador(1.3);

        Asiento asiento = new Asiento();
        asiento.setId(6L);
        asiento.setFila("B");
        asiento.setNumero(1);
        asiento.setTipoAsiento(tipo);

        Teatro teatro = new Teatro();
        teatro.setId(1L);
        teatro.setNombre("Teatro de Las Nobles Bestias");

        Sala sala = new Sala();
        sala.setId(1L);
        sala.setNombre("Sala 1");
        sala.setTeatro(teatro);
        asiento.setSala(sala);

        Obra obra = new Obra();
        obra.setId(1L);
        obra.setTitulo("Toc Toc");
        obra.setTipo(Obra.Tipo.TEATRAL);
        obra.setClasificacion("ATP");
        obra.setDuracionMinutos(90);
        obra.setImagenUrl("/assets/obras/toc-toc.jpg");
        obra.setAficheUrl("/assets/obras/toc-toc.jpg");
        obra.setGenero("Teatro • Comedia");

        Funcion funcion = new Funcion();
        funcion.setId(1L);
        funcion.setFechaHora(FUNCION);
        funcion.setPrecio(30000.0);
        funcion.setObra(obra);
        funcion.setSala(sala);

        Entrada entrada = new Entrada();
        entrada.setId(12L);
        entrada.setCodigo("MTF-9F2C1A7B4E60");
        entrada.setEstado("ACTIVA");
        entrada.setPrecioPagado(new BigDecimal("39000.00"));
        entrada.setCompra(compra);
        entrada.setAsiento(asiento);
        entrada.setFuncion(funcion);
        return entrada;
    }

    private static Ticket ticket(Entrada entrada) {
        Ticket ticket = new Ticket();
        ticket.setId(12L);
        ticket.setCodigo(entrada.getCodigo());
        ticket.setFechaEmision(LocalDateTime.of(2026, 11, 29, 21, 15));
        ticket.setEntrada(entrada);
        ticket.setObraTitulo("Toc Toc");
        ticket.setObraClasificacion("ATP");
        ticket.setFuncionFechaHora(FUNCION);
        ticket.setTeatroNombre("Teatro de Las Nobles Bestias");
        ticket.setSalaNombre("Sala 1");
        ticket.setButacaFila("B");
        ticket.setButacaNumero(1);
        ticket.setPrecioPagado(new BigDecimal("39000.00"));
        return ticket;
    }
}
