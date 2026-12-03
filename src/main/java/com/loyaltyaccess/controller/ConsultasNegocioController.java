package com.loyaltyaccess.controller;

import com.loyaltyaccess.dto.ClienteFrecuente;
import com.loyaltyaccess.dto.ClienteInactivo;
import com.loyaltyaccess.dto.MovimientoResumen;
import com.loyaltyaccess.service.ConsultasNegocioService;
import java.time.Instant;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Consultas de historial y clientes para el dueño del negocio (B21). */
@RestController
@RequestMapping("/api/negocios/{id}")
public class ConsultasNegocioController {

	private final ConsultasNegocioService consultas;

	public ConsultasNegocioController(ConsultasNegocioService consultas) {
		this.consultas = consultas;
	}

	@GetMapping("/movimientos")
	public List<MovimientoResumen> historial(@PathVariable Long id,
			@RequestParam(required = false) String tipo,
			@RequestParam(defaultValue = "100") int limite) {
		return consultas.historial(id, tipo, limite);
	}

	@GetMapping("/clientes/frecuentes")
	public List<ClienteFrecuente> frecuentes(@PathVariable Long id,
			@RequestParam(defaultValue = "30") int dias,
			@RequestParam(defaultValue = "10") int limite) {
		return consultas.frecuentes(id, dias, limite, Instant.now());
	}

	@GetMapping("/clientes/inactivos")
	public List<ClienteInactivo> inactivos(@PathVariable Long id,
			@RequestParam(defaultValue = "60") int dias) {
		return consultas.inactivos(id, dias, Instant.now());
	}
}
