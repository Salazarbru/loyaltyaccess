package com.loyaltyaccess.service;

import com.loyaltyaccess.dto.ClienteFrecuente;
import com.loyaltyaccess.dto.ClienteInactivo;
import com.loyaltyaccess.dto.MovimientoResumen;
import com.loyaltyaccess.entity.MovimientoLealtad;
import com.loyaltyaccess.entity.TarjetaCliente;
import com.loyaltyaccess.repository.MovimientoLealtadRepository;
import com.loyaltyaccess.repository.TarjetaClienteRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Consultas del dueño sobre su historial (RF16, RF17), clientes frecuentes (RF22)
 * e inactivos (RF23). Todas leen el negocio indicado y nunca datos de otro negocio (RNF10).
 */
@Service
public class ConsultasNegocioService {

	private static final int MAX_LIMITE = 200;
	private static final int MAX_DIAS = 3650;

	private final MovimientoLealtadRepository movimientos;
	private final TarjetaClienteRepository tarjetas;

	public ConsultasNegocioService(MovimientoLealtadRepository movimientos, TarjetaClienteRepository tarjetas) {
		this.movimientos = movimientos;
		this.tarjetas = tarjetas;
	}

	@Transactional(readOnly = true)
	public List<MovimientoResumen> historial(Long negocioId, String tipo, int limite) {
		validarRango("limite", limite, 1, MAX_LIMITE);
		String filtro = tipo == null || tipo.isBlank() ? null : tipo.trim().toUpperCase();
		return movimientos.findByNegocioIdOrderByFechaDesc(negocioId).stream()
			.filter(m -> filtro == null || filtro.equals(m.getTipo()))
			.limit(limite)
			.map(MovimientoResumen::de)
			.toList();
	}

	@Transactional(readOnly = true)
	public List<ClienteFrecuente> frecuentes(Long negocioId, int dias, int limite, Instant ahora) {
		validarRango("dias", dias, 1, MAX_DIAS);
		validarRango("limite", limite, 1, MAX_LIMITE);
		Instant desde = ahora.minus(Duration.ofDays(dias));
		Map<Long, Long> compras = new HashMap<>();
		for (MovimientoLealtad m : movimientos.findByNegocioIdOrderByFechaDesc(negocioId)) {
			if ("COMPRA".equals(m.getTipo()) && !m.getFecha().isBefore(desde)) {
				compras.merge(m.getTarjetaId(), 1L, Long::sum);
			}
		}
		Map<Long, String> nombres = nombres(negocioId);
		return compras.entrySet().stream()
			.sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
			.limit(limite)
			.map(e -> new ClienteFrecuente(e.getKey(), nombres.get(e.getKey()), e.getValue()))
			.toList();
	}

	@Transactional(readOnly = true)
	public List<ClienteInactivo> inactivos(Long negocioId, int dias, Instant ahora) {
		validarRango("dias", dias, 1, MAX_DIAS);
		Map<Long, Instant> ultima = new HashMap<>();
		// La lista viene del más reciente al más antiguo: el primero que aparece por tarjeta es su última actividad.
		for (MovimientoLealtad m : movimientos.findByNegocioIdOrderByFechaDesc(negocioId)) {
			ultima.putIfAbsent(m.getTarjetaId(), m.getFecha());
		}
		Instant limite = ahora.minus(Duration.ofDays(dias));
		return tarjetas.findByNegocioId(negocioId).stream()
			.filter(t -> {
				Instant u = ultima.get(t.getId());
				return u == null || u.isBefore(limite);
			})
			.map(t -> new ClienteInactivo(t.getId(), t.getNombre(), ultima.get(t.getId())))
			.toList();
	}

	private Map<Long, String> nombres(Long negocioId) {
		Map<Long, String> mapa = new HashMap<>();
		for (TarjetaCliente t : tarjetas.findByNegocioId(negocioId)) {
			mapa.put(t.getId(), t.getNombre());
		}
		return mapa;
	}

	private void validarRango(String campo, int valor, int min, int max) {
		if (valor < min || valor > max) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
				campo + " debe estar entre " + min + " y " + max);
		}
	}
}
