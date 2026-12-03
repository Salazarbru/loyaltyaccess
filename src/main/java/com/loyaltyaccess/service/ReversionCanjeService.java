package com.loyaltyaccess.service;

import com.loyaltyaccess.dto.AnulacionCanjeResponse;
import com.loyaltyaccess.entity.MovimientoLealtad;
import com.loyaltyaccess.entity.TarjetaCliente;
import com.loyaltyaccess.repository.MovimientoLealtadRepository;
import com.loyaltyaccess.repository.TarjetaClienteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Revierte un canje (RF28, HU-06). El canje original no se borra ni se modifica:
 * se registra un movimiento ANULACION que devuelve los puntos y referencia al original.
 */
@Service
public class ReversionCanjeService {

	private static final int MAX_MOTIVO = 200;

	private final MovimientoLealtadRepository movimientos;
	private final TarjetaClienteRepository tarjetas;

	public ReversionCanjeService(MovimientoLealtadRepository movimientos, TarjetaClienteRepository tarjetas) {
		this.movimientos = movimientos;
		this.tarjetas = tarjetas;
	}

	@Transactional
	public AnulacionCanjeResponse revertir(Long negocioId, Long movimientoId, String motivo) {
		String motivoLimpio = validarMotivo(motivo);
		MovimientoLealtad original = movimientos.findByNegocioIdAndId(negocioId, movimientoId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
				"Movimiento no encontrado en este negocio"));
		if (!"CANJE".equals(original.getTipo())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se pueden revertir canjes");
		}
		if (yaRevertido(negocioId, movimientoId)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "El canje ya fue revertido");
		}
		// Bloquear la tarjeta antes de tocar el saldo, y volver a validar dentro del bloqueo.
		TarjetaCliente tarjeta = tarjetas.bloquear(negocioId, original.getTarjetaId())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
				"Cliente no encontrado en este negocio"));
		if (yaRevertido(negocioId, movimientoId)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "El canje ya fue revertido");
		}

		// El canje guarda unidades negativas (-costo); revertir devuelve ese costo.
		long devuelto = -original.getUnidades();
		long saldo = tarjeta.getSaldo() + devuelto;
		tarjeta.setSaldo(saldo);

		MovimientoLealtad anulacion = new MovimientoLealtad();
		anulacion.setNegocioId(negocioId);
		anulacion.setTarjetaId(tarjeta.getId());
		anulacion.setClaveIdempotencia("ANULACION-" + movimientoId);
		anulacion.setTipo("ANULACION");
		anulacion.setUnidades(devuelto);
		anulacion.setSaldoResultante(saldo);
		anulacion.setPremioId(original.getPremioId());
		anulacion.setMovimientoOriginalId(movimientoId);
		anulacion.setMotivo(motivoLimpio);
		MovimientoLealtad guardado = movimientos.save(anulacion);

		return new AnulacionCanjeResponse(movimientoId, guardado.getId(), saldo, devuelto);
	}

	private boolean yaRevertido(Long negocioId, Long movimientoId) {
		return movimientos.existsByNegocioIdAndMovimientoOriginalId(negocioId, movimientoId);
	}

	private String validarMotivo(String motivo) {
		if (motivo == null || motivo.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El motivo es obligatorio");
		}
		String limpio = motivo.trim();
		if (limpio.length() > MAX_MOTIVO) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El motivo no puede pasar de 200 caracteres");
		}
		return limpio;
	}
}
