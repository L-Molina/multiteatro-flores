package com.tpouade.multiteatro.service;

import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.tpouade.multiteatro.exception.ConflictoException;
import com.tpouade.multiteatro.exception.RecursoNoEncontradoException;
import com.tpouade.multiteatro.model.Teatro;
import com.tpouade.multiteatro.repository.SalaRepository;
import com.tpouade.multiteatro.repository.TeatroRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class TeatroService {

    private final TeatroRepository teatroRepository;
    private final SalaRepository salaRepository;

    public TeatroService(TeatroRepository teatroRepository, SalaRepository salaRepository) {
        this.teatroRepository = teatroRepository;
        this.salaRepository = salaRepository;
    }

    public List<Teatro> findAll() {
        return teatroRepository.findAll();
    }

    public Optional<Teatro> findById(Long id) {
        return teatroRepository.findById(id);
    }

    public Teatro save(Teatro teatro) {
        return teatroRepository.save(teatro);
    }

    public void deleteById(Long id) {
        teatroRepository.deleteById(id);
    }

    public void eliminar(Long id) {
        Teatro teatro = teatroRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Teatro no encontrado"));

        if (salaRepository.existsByTeatro_Id(id)) {
            throw new ConflictoException(
                    "TEATRO_CON_SALAS",
                    "El teatro tiene salas asociadas. No se puede eliminar.");
        }

        try {
            teatroRepository.delete(teatro);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictoException("DATOS_RELACIONADOS", "No se puede eliminar el teatro por restricciones de datos relacionados.");
        }
    }
}
