package com.tpouade.multiteatro.service;

import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.tpouade.multiteatro.exception.ConflictoException;
import com.tpouade.multiteatro.exception.RecursoNoEncontradoException;
import com.tpouade.multiteatro.model.Sala;
import com.tpouade.multiteatro.repository.AsientoRepository;
import com.tpouade.multiteatro.repository.FuncionRepository;
import com.tpouade.multiteatro.repository.SalaRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class SalaService {

    private final SalaRepository salaRepository;
    private final FuncionRepository funcionRepository;
    private final AsientoRepository asientoRepository;

    public SalaService(SalaRepository salaRepository,
                       FuncionRepository funcionRepository,
                       AsientoRepository asientoRepository) {
        this.salaRepository = salaRepository;
        this.funcionRepository = funcionRepository;
        this.asientoRepository = asientoRepository;
    }

    public List<Sala> findAll() {
        return salaRepository.findAll();
    }

    public Optional<Sala> findById(Long id) {
        return salaRepository.findById(id);
    }

    public Sala save(Sala sala) {
        return salaRepository.save(sala);
    }

    public void deleteById(Long id) {
        salaRepository.deleteById(id);
    }

    public void eliminar(Long id) {
        Sala sala = salaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Sala no encontrada"));

        if (funcionRepository.existsBySala_Id(id)) {
            throw new ConflictoException(
                    "SALA_CON_FUNCIONES",
                    "La sala tiene funciones asociadas. No se puede eliminar.");
        }

        try {
            asientoRepository.deleteBySala_Id(id);
            salaRepository.delete(sala);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictoException("DATOS_RELACIONADOS", "No se puede eliminar la sala por restricciones de datos relacionados.");
        }
    }
}
