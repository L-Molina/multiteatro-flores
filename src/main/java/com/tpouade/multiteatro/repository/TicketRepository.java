package com.tpouade.multiteatro.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.tpouade.multiteatro.model.Ticket;

import jakarta.persistence.LockModeType;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByEntrada_Compra_Id(Long compraId);

    List<Ticket> findByEntrada_Compra_IdIn(Collection<Long> compraIds);

    Optional<Ticket> findByCodigo(String codigo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Ticket t where t.codigo = :codigo")
    Optional<Ticket> findByCodigoForUpdate(@Param("codigo") String codigo);

    Optional<Ticket> findByEntrada_Id(Long entradaId);

    /**
     * El ticket NO tiene usuario_id, asi que para traer los de un cliente hay
     * que cruzar entrada -> compra -> usuario. Esa es la consecuencia concreta
     * de no guardar el id del comprador en el comprobante.
     */
    List<Ticket> findByEntrada_Compra_Usuario_IdOrderByFechaEmisionDesc(Long usuarioId);
}
