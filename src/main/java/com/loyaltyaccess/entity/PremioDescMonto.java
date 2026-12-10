package com.loyaltyaccess.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("DESCUENTO_MONTO")
public class PremioDescMonto extends Premio {

    @Column(name = "monto_descuento", precision = 12, scale = 2)
    private BigDecimal monto;

    protected PremioDescMonto() {
    }

    public PremioDescMonto(Long negocioId, String nombre, Long costoPuntos,
                           Integer existencias, LocalDate vigenciaHasta,
                           String nivelMinimo, BigDecimal monto) {
        super(negocioId, nombre, costoPuntos, existencias, vigenciaHasta, nivelMinimo);
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto del descuento debe ser positivo");
        }
        this.monto = monto;
    }

    @Override
    public Beneficio aplicar() {
        return new Beneficio("DESCUENTO_MONTO", getNombre(), monto);
    }

    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "El monto del descuento debe ser positivo"
            );
        }
        this.monto = monto;
    }
}
