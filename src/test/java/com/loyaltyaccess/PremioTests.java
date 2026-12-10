package com.loyaltyaccess;

import com.loyaltyaccess.entity.PremioProducto;
import com.loyaltyaccess.entity.PremioDescPorcentaje;
import com.loyaltyaccess.entity.PremioDescMonto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PremioTests {

    private PremioProducto crearPremio(
            Integer existencias,
            LocalDate vigencia
    ) {
        return new PremioProducto(
                1L,
                "Premio de prueba",
                80L,
                existencias,
                vigencia,
                null,
                "Producto de prueba"
        );
    }

    @Test
    void premioActivoConExistenciasYVigenciaEsDisponible() {
        PremioProducto premio = crearPremio(
                5,
                LocalDate.of(2026, 12, 31)
        );

        assertTrue(premio.estaDisponible(
                LocalDate.of(2026, 11, 30)
        ));
    }

    @Test
    void premioVencidoNoEstaDisponible() {
        PremioProducto premio = crearPremio(
                5,
                LocalDate.of(2026, 11, 29)
        );

        assertFalse(premio.estaDisponible(
                LocalDate.of(2026, 11, 30)
        ));
    }

    @Test
    void premioSinExistenciasNoEstaDisponible() {
        PremioProducto premio = crearPremio(
                0,
                LocalDate.of(2026, 12, 31)
        );

        assertFalse(premio.estaDisponible(
                LocalDate.of(2026, 11, 30)
        ));
    }

    @Test
    void premioDesactivadoNoEstaDisponible() {
        PremioProducto premio = crearPremio(
                5,
                LocalDate.of(2026, 12, 31)
        );

        premio.setActivo(false);

        assertFalse(premio.estaDisponible(
                LocalDate.of(2026, 11, 30)
        ));
    }

    @Test
    void fechaLimiteDeVigenciaTodaviaEsValida() {
        PremioProducto premio = crearPremio(
                5,
                LocalDate.of(2026, 11, 30)
        );

        assertTrue(premio.estaDisponible(
                LocalDate.of(2026, 11, 30)
        ));
    }

    @Test
    void reducirExistenciasDisminuyeInventario() {
        PremioProducto premio = crearPremio(
                3,
                LocalDate.of(2026, 12, 31)
        );

        premio.reducirExistencias();

        assertEquals(2, premio.getExistencias());
    }

    @Test
    void reducirExistenciasNoPermiteInventarioNegativo() {
        PremioProducto premio = crearPremio(
                0,
                LocalDate.of(2026, 12, 31)
        );

        assertThrows(
                IllegalStateException.class,
                premio::reducirExistencias
        );

        assertEquals(0, premio.getExistencias());
    }

    @Test
    void constructorRechazaPorcentajeFueraDeRango() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PremioDescPorcentaje(
                        1L, "Descuento", 80L, 5,
                        null, null, new BigDecimal("101")
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new PremioDescPorcentaje(
                        1L, "Descuento", 80L, 5,
                        null, null, BigDecimal.ZERO
                )
        );
    }

    @Test
    void setterRechazaPorcentajeFueraDeRango() {
        PremioDescPorcentaje premio = new PremioDescPorcentaje(
                1L, "Descuento", 80L, 5,
                null, null, new BigDecimal("15")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> premio.setPorcentaje(new BigDecimal("120"))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> premio.setPorcentaje(null)
        );

        assertEquals(
                new BigDecimal("15"),
                premio.getPorcentaje()
        );
    }

    @Test
    void constructorYSetterRechazanMontoNoPositivo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PremioDescMonto(
                        1L, "Descuento", 80L, 5,
                        null, null, BigDecimal.ZERO
                )
        );

        PremioDescMonto premio = new PremioDescMonto(
                1L, "Descuento", 80L, 5,
                null, null, new BigDecimal("100")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> premio.setMonto(new BigDecimal("-10"))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> premio.setMonto(null)
        );

        assertEquals(
                new BigDecimal("100"),
                premio.getMonto()
        );
    }
}
