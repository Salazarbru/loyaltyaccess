package com.loyaltyaccess.regla;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface ReglaAcumulacion {

    record DatosCompra(BigDecimal monto, LocalDateTime fecha, String idExterno) {
        public DatosCompra {
            if (monto == null || monto.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("El monto de la compra no puede ser negativo");
            }
            if (fecha == null) {
                fecha = LocalDateTime.now();
            }
        }
    }

    int calcular(DatosCompra compra, int saldoActual);
}