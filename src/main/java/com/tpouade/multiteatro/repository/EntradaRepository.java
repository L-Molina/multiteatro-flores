package com.tpouade.multiteatro.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.tpouade.multiteatro.model.Entrada;

import jakarta.persistence.LockModeType;

public interface EntradaRepository extends JpaRepository<Entrada, Long> {

    List<Entrada> findByCompra_Usuario_Id(Long usuarioId);

    boolean existsByCodigo(String codigo);

    Optional<Entrada> findByCodigo(String codigo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Entrada e where e.codigo = :codigo")
    Optional<Entrada> findByCodigoForUpdate(@Param("codigo") String codigo);

    /**
     * Entradas de una funcion que todavia ocupan butaca. Se usa para armar el
     * mapa de asientos: una entrada CANCELADA libera el asiento.
     */
    List<Entrada> findByFuncion_IdAndEstado(Long funcionId, String estado);
}
