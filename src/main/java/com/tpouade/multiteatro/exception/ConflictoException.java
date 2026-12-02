package com.tpouade.multiteatro.exception;

/**
 * Conflicto de negocio: el recurso ya existe o la operación choca con un
 * estado actual (por ejemplo, un email ya registrado).
 */
public class ConflictoException extends RuntimeException {

    private final String codigo;

    public ConflictoException(String mensaje) {
        super(mensaje);
        this.codigo = "CONFLICTO";
    }

    public ConflictoException(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}
