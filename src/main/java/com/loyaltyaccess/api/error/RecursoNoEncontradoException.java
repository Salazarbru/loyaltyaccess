package com.loyaltyaccess.api.error;

/** Excepción de dominio para recursos que no existen. */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
