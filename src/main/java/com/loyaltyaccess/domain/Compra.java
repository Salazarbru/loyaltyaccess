package com.loyaltyaccess.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/** Datos mínimos de una compra usados por las reglas de acumulación. */
public record Compra(BigDecimal monto, LocalDateTime fecha, String idExterno) {
    public Compra {
        Objects.requireNonNull(monto, "El monto de la compra es obligatorio");
        if (monto.signum() < 0) {
            throw new IllegalArgumentException("El monto de la compra no puede ser negativo");
        }
        Objects.requireNonNull(fecha, "La fecha de la compra es obligatoria");
    }
}
