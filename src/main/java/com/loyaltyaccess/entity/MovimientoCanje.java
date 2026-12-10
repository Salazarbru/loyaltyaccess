package com.loyaltyaccess.entity;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("CANJE")
public class MovimientoCanje extends MovimientoLealtad {

    // Nullable a nivel de tabla porque los movimientos LEALTAD
    // históricos no tienen una referencia al nuevo catálogo.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "premio_catalogo_id")
    private Premio premio;

    protected MovimientoCanje() {
    }

    public MovimientoCanje(Premio premio) {
        setPremio(premio);
    }

    public Premio getPremio() {
        return premio;
    }

    public void setPremio(Premio premio) {
        if (premio == null) {
            throw new IllegalArgumentException("El premio es obligatorio");
        }
        this.premio = premio;
    }
}
