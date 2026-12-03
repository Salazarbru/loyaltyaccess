package com.loyaltyaccess.domain.regla;

import com.loyaltyaccess.domain.Compra;
import com.loyaltyaccess.domain.TarjetaLealtad;

import java.util.Objects;

/** Otorga una cantidad fija de sellos por cada visita/compra registrada. */
public final class ReglaPorVisita implements ReglaAcumulacion {
    private final int sellosPorVisita;
    private final int metaSellos;

    public ReglaPorVisita(int sellosPorVisita, int metaSellos) {
        if (sellosPorVisita <= 0) {
            throw new IllegalArgumentException("sellosPorVisita debe ser mayor que cero");
        }
        if (metaSellos <= 0) {
            throw new IllegalArgumentException("metaSellos debe ser mayor que cero");
        }
        this.sellosPorVisita = sellosPorVisita;
        this.metaSellos = metaSellos;
    }

    @Override
    public int calcular(Compra compra, TarjetaLealtad tarjeta) {
        Objects.requireNonNull(compra, "La compra/visita es obligatoria");
        Objects.requireNonNull(tarjeta, "La tarjeta es obligatoria");
        return sellosPorVisita;
    }

    public int getSellosPorVisita() { return sellosPorVisita; }
    public int getMetaSellos() { return metaSellos; }
}
