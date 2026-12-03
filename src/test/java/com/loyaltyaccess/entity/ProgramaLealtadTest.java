package com.loyaltyaccess.entity;

import com.loyaltyaccess.domain.Compra;
import com.loyaltyaccess.domain.TarjetaLealtad;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ProgramaLealtadTest {
    @Test
    void programaPuntosSeleccionaReglaPorMonto() {
        var programa = new ProgramaLealtad("Club", 12, 1, TipoAcumulacion.PUNTOS,
                7L, new BigDecimal("10"), 100, null, null);
        assertEquals(5, programa.calcular(
                new Compra(new BigDecimal("50"), LocalDateTime.now(), "x"), new TarjetaLealtad(1L)));
    }

    @Test
    void programaSellosSeleccionaReglaPorVisita() {
        var programa = new ProgramaLealtad("Sellos", 12, 1, TipoAcumulacion.SELLOS,
                7L, null, null, 2, 10);
        assertEquals(2, programa.calcular(
                new Compra(new BigDecimal("50"), LocalDateTime.now(), "x"), new TarjetaLealtad(1L)));
    }

    @Test
    void cambiarReglaAfectaCalculosPosteriores() {
        var programa = new ProgramaLealtad("Club", 12, 1, TipoAcumulacion.PUNTOS,
                7L, new BigDecimal("10"), 100, null, null);
        var compra = new Compra(new BigDecimal("50"), LocalDateTime.now(), "x");
        assertEquals(5, programa.calcular(compra, new TarjetaLealtad(1L)));
        programa.actualizar("Club", 12, 1, TipoAcumulacion.PUNTOS,
                new BigDecimal("5"), 100, null, null);
        assertEquals(10, programa.calcular(compra, new TarjetaLealtad(1L)));
        // Los resultados de compras anteriores deben persistirse como movimientos inmutables;
        // actualizar la regla no reescribe esos movimientos.
    }
}
