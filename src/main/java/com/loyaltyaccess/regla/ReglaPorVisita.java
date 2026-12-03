package com.loyaltyaccess.regla;

public class ReglaPorVisita implements ReglaAcumulacion {

    private final int sellosPorVisita;
    private final int metaSellos;

    public ReglaPorVisita(int sellosPorVisita, int metaSellos) {
        if (sellosPorVisita <= 0) {
            throw new IllegalArgumentException("Los sellos por visita deben ser mayores a cero");
        }
        if (metaSellos <= 0) {
            throw new IllegalArgumentException("La meta de sellos debe ser mayor a cero");
        }
        this.sellosPorVisita = sellosPorVisita;
        this.metaSellos = metaSellos;
    }

    @Override
    public int calcular(DatosCompra compra, int saldoActual) {
        if (compra == null) {
            throw new IllegalArgumentException("Los datos de la compra son obligatorios");
        }
        return sellosPorVisita;
    }

    public int getSellosPorVisita() {
        return sellosPorVisita;
    }

    public int getMetaSellos() {
        return metaSellos;
    }
}