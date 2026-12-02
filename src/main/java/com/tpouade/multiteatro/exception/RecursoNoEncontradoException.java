package com.tpouade.multiteatro.exception;

public class RecursoNoEncontradoException extends RuntimeException {

    private final String codigo;

    public RecursoNoEncontradoException(String mensaje) {
        this("RECURSO_NO_ENCONTRADO", mensaje);
    }

    public RecursoNoEncontradoException(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}
