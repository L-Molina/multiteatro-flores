package com.tpouade.multiteatro.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import com.tpouade.multiteatro.dto.CompraDetalleDTO;
import com.tpouade.multiteatro.dto.CompraResumenDTO;
import com.tpouade.multiteatro.exception.AccesoDenegadoException;
import com.tpouade.multiteatro.exception.RecursoNoEncontradoException;
import com.tpouade.multiteatro.model.Asiento;
import com.tpouade.multiteatro.model.Compra;
import com.tpouade.multiteatro.model.Entrada;
import com.tpouade.multiteatro.model.Funcion;
import com.tpouade.multiteatro.model.Obra;
import com.tpouade.multiteatro.model.Ticket;
import com.tpouade.multiteatro.model.Usuario;
import com.tpouade.multiteatro.repository.AsientoRepository;
import com.tpouade.multiteatro.repository.CompraRepository;
import com.tpouade.multiteatro.repository.EntradaRepository;
import com.tpouade.multiteatro.repository.FuncionRepository;
import com.tpouade.multiteatro.repository.TicketRepository;

class CompraServiceTest {

    private static final LocalDateTime FUNCION = LocalDateTime.of(2026, 12, 1, 20, 0);

    private final CompraRepository compraRepository = mock(CompraRepository.class);
    private final FuncionRepository funcionRepository = mock(FuncionRepository.class);
    private final AsientoRepository asientoRepository = mock(AsientoRepository.class);
    private final EntradaRepository entradaRepository = mock(EntradaRepository.class);
    private final ApplicationEventPublisher eventoPublisher = mock(ApplicationEventPublisher.class);
    private final ComprobanteStorageService comprobanteStorage = mock(ComprobanteStorageService.class);
    private final CodigoEntradaService codigoEntradaService = mock(CodigoEntradaService.class);
    private final TicketService ticketService = mock(TicketService.class);
    private final TicketRepository ticketRepository = mock(TicketRepository.class);

    private final CompraService service = new CompraService(
            compraRepository, funcionRepository, asientoRepository, entradaRepository,
            eventoPublisher, comprobanteStorage, codigoEntradaService, ticketService,
            ticketRepository, new CompraMapper());

    @Test
    void listarCargaEntradasUnaSolaVezYEnmascaraDniAjeno() {
        Compra compra = compra(7L, usuario(8L, Usuario.Rol.CLIENTE));
        when(compraRepository.findByUsuario_Id(2L)).thenReturn(List.of(compra));
        when(entradaRepository.findByCompra_IdIn(List.of(7L)))
                .thenReturn(List.of(entrada(compra)));
        Usuario admin = usuario(2L, Usuario.Rol.ADMIN);

        List<CompraResumenDTO> resultado = service.listar(admin);

        assertEquals(1, resultado.size());
        assertEquals("****3456", resultado.get(0).titularDni());
        assertEquals(List.of("B-1"), resultado.get(0).butacas());
        assertEquals("Toc Toc", resultado.get(0).obraTitulo());
        verify(compraRepository, never()).findAll();
        verify(entradaRepository).findByCompra_IdIn(List.of(7L));
    }

    @Test
    void listarDuenoVeDniCompleto() {
        Compra compra = compra(7L, usuario(8L, Usuario.Rol.CLIENTE));
        when(compraRepository.findByUsuario_Id(8L)).thenReturn(List.of(compra));

        List<CompraResumenDTO> resultado = service.listar(usuario(8L, Usuario.Rol.CLIENTE));

        assertEquals("30123456", resultado.get(0).titularDni());
    }

    @Test
    void detalleNiegaAccesoAlQueNoEsDuenoNiSuperadmin() {
        when(compraRepository.findById(7L))
                .thenReturn(Optional.of(compra(7L, usuario(8L, Usuario.Rol.CLIENTE))));

        assertThrows(AccesoDenegadoException.class,
                () -> service.detalle(usuario(9L, Usuario.Rol.CLIENTE), 7L));
        verifyNoInteractions(entradaRepository, ticketRepository);
    }

    @Test
    void detalleSuperadminEnmascaraDniYCargaTicket() {
        Compra compra = compra(7L, usuario(8L, Usuario.Rol.CLIENTE));
        Entrada entrada = entrada(compra);
        Ticket ticket = ticket(entrada);
        when(compraRepository.findById(7L)).thenReturn(Optional.of(compra));
        when(entradaRepository.findByCompra_Id(7L)).thenReturn(List.of(entrada));
        when(ticketRepository.findByEntrada_Compra_Id(7L)).thenReturn(List.of(ticket));

        CompraDetalleDTO detalle = service.detalle(usuario(1L, Usuario.Rol.SUPERADMIN), 7L);

        assertEquals("****3456", detalle.titularDni());
        assertEquals(1, detalle.entradas().size());
        assertEquals("MTF-9F2C1A7B4E60", detalle.entradas().get(0).ticket().codigo());
        assertEquals("MTF-9F2C1A7B4E60", detalle.entradas().get(0).ticket().entradaCodigo());
    }

    @Test
    void detalleCompraInexistenteDevuelve404() {
        when(compraRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> service.detalle(usuario(1L, Usuario.Rol.SUPERADMIN), 99L));
    }

    private static Usuario usuario(Long id, Usuario.Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNombre("Usuario" + id);
        usuario.setEmail("usuario" + id + "@example.com");
        usuario.setRol(rol);
        return usuario;
    }

    private static Compra compra(Long id, Usuario usuario) {
        Compra compra = new Compra();
        compra.setId(id);
        compra.setFecha(LocalDateTime.of(2026, 11, 29, 21, 15));
        compra.setEstado("CONFIRMADA");
        compra.setTotal(new BigDecimal("39000.00"));
        compra.setMontoTotal(39000.0);
        compra.setUsuario(usuario);
        compra.setTitularNombre("Facundo Morales");
        compra.setTitularDni("30123456");
        compra.setTitularEmail("facundo@example.com");
        return compra;
    }

    private static Entrada entrada(Compra compra) {
        Asiento asiento = new Asiento();
        asiento.setId(6L);
        asiento.setFila("B");
        asiento.setNumero(1);

        Obra obra = new Obra();
        obra.setId(1L);
        obra.setTitulo("Toc Toc");

        Funcion funcion = new Funcion();
        funcion.setId(1L);
        funcion.setFechaHora(FUNCION);
        funcion.setObra(obra);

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
        ticket.setFuncionFechaHora(FUNCION);
        ticket.setSalaNombre("Sala 1");
        ticket.setPrecioPagado(new BigDecimal("39000.00"));
        return ticket;
    }
}
