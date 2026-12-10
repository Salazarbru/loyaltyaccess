package com.loyaltyaccess.domain.regla;

import com.loyaltyaccess.domain.Compra;
import com.loyaltyaccess.domain.TarjetaLealtad;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ReglaPorMontoTest {
    private final TarjetaLealtad tarjeta = new TarjetaLealtad(1L);

    @Test
    void calculaUnPuntoPorCadaDiezPesos() {
        var regla = new ReglaPorMonto(new BigDecimal("10.00"), 100);
        var compra = new Compra(new BigDecimal("50.00"), LocalDateTime.now(), "venta-1");
        assertEquals(5, regla.calcular(compra, tarjeta));
    }

    @Test
    void redondeaHaciaAbajo() {
        var regla = new ReglaPorMonto(new BigDecimal("10"), 100);
        var compra = new Compra(new BigDecimal("59.99"), LocalDateTime.now(), null);
        assertEquals(5, regla.calcular(compra, tarjeta));
    }

    @Test
    void respetaElTopePorCompra() {
        var regla = new ReglaPorMonto(new BigDecimal("1"), 20);
        var compra = new Compra(new BigDecimal("500"), LocalDateTime.now(), null);
        assertEquals(20, regla.calcular(compra, tarjeta));
    }

    @Test
    void rechazaMontoPorPuntoCeroONegativo() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new ReglaPorMonto(BigDecimal.ZERO, 10)),
                () -> assertThrows(IllegalArgumentException.class, () -> new ReglaPorMonto(new BigDecimal("-1"), 10))
        );
    }

    @Test
    void rechazaTopeCeroONegativo() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new ReglaPorMonto(BigDecimal.ONE, 0)),
                () -> assertThrows(IllegalArgumentException.class, () -> new ReglaPorMonto(BigDecimal.ONE, -1))
        );
    }
}
