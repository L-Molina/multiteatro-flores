package com.tpouade.multiteatro.service;

import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.tpouade.multiteatro.repository.EntradaRepository;

@Service
public class CodigoEntradaService {

    /** Formato canonico de la entrada: TCK- + 10 caracteres alfanumericos. */
    private static final String PREFIJO = "TCK-";
    private static final int LONGITUD_CODIGO = 10;
    private static final int MAX_INTENTOS = 5;

    private final EntradaRepository entradaRepository;

    public CodigoEntradaService(EntradaRepository entradaRepository) {
        this.entradaRepository = entradaRepository;
    }

    public String generar() {
        for (int intento = 0; intento < MAX_INTENTOS; intento++) {
            String codigo = PREFIJO + UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, LONGITUD_CODIGO)
                    .toUpperCase(Locale.ROOT);
            if (!entradaRepository.existsByCodigo(codigo)) {
                return codigo;
            }
        }
        throw new IllegalStateException(
                "No se pudo generar un código único para la entrada después de "
                        + MAX_INTENTOS + " intentos.");
    }
}
