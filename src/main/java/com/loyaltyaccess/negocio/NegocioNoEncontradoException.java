package com.loyaltyaccess.negocio;

public class NegocioNoEncontradoException extends RuntimeException {
    public NegocioNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}