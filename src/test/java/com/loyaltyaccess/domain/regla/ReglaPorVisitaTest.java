package com.loyaltyaccess.domain.regla;

import com.loyaltyaccess.domain.Compra;
import com.loyaltyaccess.domain.TarjetaLealtad;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ReglaPorVisitaTest {
    @Test
    void otorgaLosSellosConfiguradosPorVisita() {
        var regla = new ReglaPorVisita(1, 10);
        var compra = new Compra(new BigDecimal("25.00"), LocalDateTime.now(), "venta-2");
        assertEquals(1, regla.calcular(compra, new TarjetaLealtad(1L)));
    }

    @Test
    void rechazaValoresNoPositivos() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new ReglaPorVisita(0, 10)),
                () -> assertThrows(IllegalArgumentException.class, () -> new ReglaPorVisita(1, 0)),
                () -> assertThrows(IllegalArgumentException.class, () -> new ReglaPorVisita(-1, 10))
        );
    }
}
