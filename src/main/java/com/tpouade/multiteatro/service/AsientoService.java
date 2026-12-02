package com.tpouade.multiteatro.service;

import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.tpouade.multiteatro.exception.ConflictoException;
import com.tpouade.multiteatro.exception.RecursoNoEncontradoException;
import com.tpouade.multiteatro.model.Asiento;
import com.tpouade.multiteatro.repository.AsientoRepository;
import com.tpouade.multiteatro.repository.EntradaRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class AsientoService {

    private final AsientoRepository asientoRepository;
    private final EntradaRepository entradaRepository;

    public AsientoService(AsientoRepository asientoRepository,
                          EntradaRepository entradaRepository) {
        this.asientoRepository = asientoRepository;
        this.entradaRepository = entradaRepository;
    }

    public List<Asiento> findAll() {
        return asientoRepository.findAll();
    }

    public Optional<Asiento> findById(Long id) {
        return asientoRepository.findById(id);
    }

    public Asiento save(Asiento asiento) {
        return asientoRepository.save(asiento);
    }

    public void deleteById(Long id) {
        asientoRepository.deleteById(id);
    }

    public void eliminar(Long id) {
        Asiento asiento = asientoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Asiento no encontrado"));

        if (entradaRepository.existsByAsiento_Id(id)) {
            throw new ConflictoException(
                    "ASIENTO_CON_ENTRADAS",
                    "El asiento tiene entradas asociadas. No se puede eliminar.");
        }

        try {
            asientoRepository.delete(asiento);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictoException("DATOS_RELACIONADOS", "No se puede eliminar el asiento por restricciones de datos relacionados.");
        }
    }
}
