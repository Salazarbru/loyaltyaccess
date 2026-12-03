package com.loyaltyaccess.domain;

/** Identificador mínimo de la tarjeta para el contrato de las reglas. */
public record TarjetaLealtad(Long id) {
    public TarjetaLealtad {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("La tarjeta debe tener un identificador válido");
        }
    }
}
