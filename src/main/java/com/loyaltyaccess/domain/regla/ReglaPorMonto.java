package com.loyaltyaccess.domain.regla;

import com.loyaltyaccess.domain.Compra;
import com.loyaltyaccess.domain.TarjetaLealtad;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Otorga un punto por cada unidad monetaria configurada, redondeando hacia abajo. */
public final class ReglaPorMonto implements ReglaAcumulacion {
    private final BigDecimal montoPorPunto;
    private final int topePorCompra;

    public ReglaPorMonto(BigDecimal montoPorPunto, int topePorCompra) {
        if (montoPorPunto == null || montoPorPunto.signum() <= 0) {
            throw new IllegalArgumentException("montoPorPunto debe ser mayor que cero");
        }
        this.montoPorPunto = montoPorPunto;
        if (topePorCompra <= 0) {
            throw new IllegalArgumentException("topePorCompra debe ser mayor que cero");
        }
        this.topePorCompra = topePorCompra;
    }

    @Override
    public int calcular(Compra compra, TarjetaLealtad tarjeta) {
        Objects.requireNonNull(compra, "La compra es obligatoria");
        Objects.requireNonNull(tarjeta, "La tarjeta es obligatoria");
        BigDecimal puntos = compra.monto().divide(montoPorPunto, 0, RoundingMode.DOWN);
        if (puntos.compareTo(BigDecimal.valueOf(topePorCompra)) >= 0) {
            return topePorCompra;
        }
        return puntos.intValueExact();
    }

    public BigDecimal getMontoPorPunto() { return montoPorPunto; }
    public int getTopePorCompra() { return topePorCompra; }
}
