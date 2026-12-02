package com.tpouade.multiteatro.service;

import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.tpouade.multiteatro.exception.ConflictoException;
import com.tpouade.multiteatro.exception.RecursoNoEncontradoException;
import com.tpouade.multiteatro.model.Funcion;
import com.tpouade.multiteatro.model.Obra;
import com.tpouade.multiteatro.repository.EntradaRepository;
import com.tpouade.multiteatro.repository.FuncionRepository;
import com.tpouade.multiteatro.repository.ObraRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ObraService {

    private final ObraRepository obraRepository;
    private final FuncionRepository funcionRepository;
    private final EntradaRepository entradaRepository;

    public ObraService(ObraRepository obraRepository,
                       FuncionRepository funcionRepository,
                       EntradaRepository entradaRepository) {
        this.obraRepository = obraRepository;
        this.funcionRepository = funcionRepository;
        this.entradaRepository = entradaRepository;
    }

    public List<Obra> findAll() {
        return obraRepository.findAll();
    }

    public Optional<Obra> findById(Long id) {
        return obraRepository.findById(id);
    }

    public Obra save(Obra obra) {
        return obraRepository.save(obra);
    }

    public void deleteById(Long id) {
        obraRepository.deleteById(id);
    }

    public void eliminar(Long id) {
        Obra obra = obraRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Obra no encontrada"));

        List<Funcion> funciones = funcionRepository.findByObra_Id(id);
        for (Funcion f : funciones) {
            if (entradaRepository.existsByFuncion_Id(f.getId())) {
                throw new ConflictoException(
                        "OBRA_CON_ENTRADAS",
                        "La obra tiene funciones con entradas vendidas. No se puede eliminar.");
            }
        }

        try {
            funcionRepository.deleteAll(funciones);
            obraRepository.delete(obra);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictoException("DATOS_RELACIONADOS", "No se puede eliminar la obra por restricciones de datos relacionados.");
        }
    }
}
