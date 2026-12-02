package com.tpouade.multiteatro.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.tpouade.multiteatro.model.Entrada;

import jakarta.persistence.LockModeType;

public interface EntradaRepository extends JpaRepository<Entrada, Long> {

    @EntityGraph(attributePaths = {
            "asiento", "asiento.tipoAsiento",
            "funcion", "funcion.obra",
            "funcion.sala", "funcion.sala.teatro"
    })
    List<Entrada> findByCompra_Id(Long compraId);

    /** Una sola consulta para enriquecer todas las compras del listado. */
    @EntityGraph(attributePaths = {
            "asiento", "asiento.tipoAsiento",
            "funcion", "funcion.obra",
            "funcion.sala", "funcion.sala.teatro"
    })
    List<Entrada> findByCompra_IdIn(Collection<Long> compraIds);

    List<Entrada> findByCompra_Usuario_Id(Long usuarioId);

    boolean existsByCodigo(String codigo);

    Optional<Entrada> findByCodigo(String codigo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Entrada e where e.codigo = :codigo")
    Optional<Entrada> findByCodigoForUpdate(@Param("codigo") String codigo);

    /** Compatibilidad con entradas emitidas antes de unificar el formato TCK-. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Entrada e where e.codigoLegado = :codigo")
    Optional<Entrada> findByCodigoLegadoForUpdate(@Param("codigo") String codigo);

    /**
     * Entradas de una funcion que todavia ocupan butaca. Una entrada
     * CANCELADA libera el asiento; ACTIVA y USADA lo siguen ocupando.
     */
    List<Entrada> findByFuncion_IdAndEstadoNot(Long funcionId, String estado);

    boolean existsByFuncion_Id(Long funcionId);

    boolean existsByAsiento_Id(Long asientoId);
}
