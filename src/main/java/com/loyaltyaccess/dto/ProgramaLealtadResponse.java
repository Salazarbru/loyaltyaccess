package com.loyaltyaccess.dto;

import com.loyaltyaccess.entity.ProgramaLealtad;
import com.loyaltyaccess.entity.TipoAcumulacion;

import java.math.BigDecimal;

public record ProgramaLealtadResponse(
        Long id, String nombre, int vigenciaMeses, int intervaloMinVisitas,
        TipoAcumulacion tipo, Long negocioId, BigDecimal montoPorPunto,
        Integer topePorCompra, Integer sellosPorVisita, Integer metaSellos
) {
    public static ProgramaLealtadResponse desde(ProgramaLealtad p) {
        return new ProgramaLealtadResponse(p.getId(), p.getNombre(), p.getVigenciaMeses(),
                p.getIntervaloMinVisitas(), p.getTipo(), p.getNegocioId(),
                p.getMontoPorPunto(), p.getTopePorCompra(), p.getSellosPorVisita(), p.getMetaSellos());
    }
}
