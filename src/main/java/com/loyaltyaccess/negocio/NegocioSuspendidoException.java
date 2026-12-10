package com.loyaltyaccess.negocio;

public class NegocioSuspendidoException extends RuntimeException {
    public NegocioSuspendidoException() {
        super("negocio suspendido");
    }

    public NegocioSuspendidoException(String mensaje) {
        super(mensaje);
    }
}