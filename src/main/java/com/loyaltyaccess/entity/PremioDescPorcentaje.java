package com.loyaltyaccess.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("DESCUENTO_PORCENTAJE")
public class PremioDescPorcentaje extends Premio {

    @Column(precision = 5, scale = 2)
    private BigDecimal porcentaje;

    protected PremioDescPorcentaje() {
    }

    public PremioDescPorcentaje(Long negocioId, String nombre, Long costoPuntos,
                                Integer existencias, LocalDate vigenciaHasta,
                                String nivelMinimo, BigDecimal porcentaje) {
        super(negocioId, nombre, costoPuntos, existencias, vigenciaHasta, nivelMinimo);
        if (porcentaje == null || porcentaje.compareTo(BigDecimal.ZERO) <= 0
                || porcentaje.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("El porcentaje debe ser mayor que 0 y menor o igual a 100");
        }
        this.porcentaje = porcentaje;
    }

    @Override
    public Beneficio aplicar() {
        return new Beneficio("DESCUENTO_PORCENTAJE", getNombre(), porcentaje);
    }

    public BigDecimal getPorcentaje() { return porcentaje; }
    public void setPorcentaje(BigDecimal porcentaje) {
        if (porcentaje == null
                || porcentaje.compareTo(BigDecimal.ZERO) <= 0
                || porcentaje.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException(
                    "El porcentaje debe ser mayor que 0 y menor o igual a 100"
            );
        }
        this.porcentaje = porcentaje;
    }
}
