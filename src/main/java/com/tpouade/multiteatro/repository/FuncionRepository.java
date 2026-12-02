package com.tpouade.multiteatro.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tpouade.multiteatro.model.Funcion;

public interface FuncionRepository extends JpaRepository<Funcion, Long> {

    List<Funcion> findByObra_Id(Long obraId);

    boolean existsByObra_Id(Long obraId);

    boolean existsBySala_Id(Long salaId);
}
