package com.loyaltyaccess.dto;

import com.loyaltyaccess.entity.MovimientoLealtad;
import java.time.Instant;

/** Fila del historial de movimientos del negocio (RF16, RF17). */
public record MovimientoResumen(Long id, Instant fecha, String tipo, long unidades, long saldoResultante,
                                Long tarjetaId, Long premioId, Long movimientoOriginalId, String motivo) {

	public static MovimientoResumen de(MovimientoLealtad m) {
		return new MovimientoResumen(m.getId(), m.getFecha(), m.getTipo(), m.getUnidades(),
			m.getSaldoResultante(), m.getTarjetaId(), m.getPremioId(), m.getMovimientoOriginalId(), m.getMotivo());
	}
}
