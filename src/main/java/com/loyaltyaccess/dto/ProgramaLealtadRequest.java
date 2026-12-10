package com.loyaltyaccess.dto;

import com.loyaltyaccess.entity.TipoAcumulacion;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.AssertTrue;

import java.math.BigDecimal;

public record ProgramaLealtadRequest(
        @NotBlank String nombre,
        @Positive int vigenciaMeses,
        @Positive int intervaloMinVisitas,
        @NotNull TipoAcumulacion tipo,
        @NotNull @Positive Long negocioId,
        BigDecimal montoPorPunto,
        Integer topePorCompra,
        Integer sellosPorVisita,
        Integer metaSellos
) {
    @AssertTrue(message = "Para PUNTOS se requiere montoPorPunto y topePorCompra positivos; para SELLOS se requieren sellosPorVisita y metaSellos positivos")
    public boolean isReglaValida() {
        if (tipo == null) return true; // @NotNull informa el error específico.
        if (tipo == TipoAcumulacion.PUNTOS) {
            return montoPorPunto != null && montoPorPunto.signum() > 0
                    && topePorCompra != null && topePorCompra > 0;
        }
        return sellosPorVisita != null && sellosPorVisita > 0
                && metaSellos != null && metaSellos > 0;
    }
}
