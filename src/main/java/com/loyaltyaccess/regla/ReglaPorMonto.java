package com.loyaltyaccess.regla;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ReglaPorMonto implements ReglaAcumulacion {

    private final BigDecimal montoPorPunto;
    private final Integer topePorCompra;

    public ReglaPorMonto(BigDecimal montoPorPunto, Integer topePorCompra) {
        if (montoPorPunto == null || montoPorPunto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto por punto debe ser mayor a cero");
        }
        if (topePorCompra != null && topePorCompra <= 0) {
            throw new IllegalArgumentException("El tope por compra debe ser mayor a cero");
        }
        this.montoPorPunto = montoPorPunto;
        this.topePorCompra = topePorCompra;
    }

    @Override
    public int calcular(DatosCompra compra, int saldoActual) {
        if (compra == null) {
            throw new IllegalArgumentException("Los datos de la compra son obligatorios");
        }
        int puntos = compra.monto()
                .divide(montoPorPunto, 0, RoundingMode.DOWN)
                .intValue();
        if (topePorCompra != null && puntos > topePorCompra) {
            return topePorCompra;
        }
        return puntos;
    }

    public BigDecimal getMontoPorPunto() {
        return montoPorPunto;
    }

    public Integer getTopePorCompra() {
        return topePorCompra;
    }
}