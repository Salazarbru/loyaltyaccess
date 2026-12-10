package com.loyaltyaccess.controller;

import com.loyaltyaccess.dto.AltaClienteRequest;
import com.loyaltyaccess.dto.AltaClienteResponse;
import com.loyaltyaccess.service.AltaClienteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Alta de clientes del negocio (B10). */
@RestController
@RequestMapping("/api/negocios/{id}/clientes")
public class AltaClienteController {

	private final AltaClienteService altas;
	private final com.loyaltyaccess.service.AutenticacionProvisionalService auth;

	public AltaClienteController(AltaClienteService altas,
			com.loyaltyaccess.service.AutenticacionProvisionalService auth) {
		this.altas = altas;
		this.auth = auth;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public AltaClienteResponse registrar(@PathVariable Long id, @RequestBody AltaClienteRequest request,
			@RequestHeader(value = "X-Operador-Token", required = false) String token) {
		if (!auth.valida(id, token)) {
			throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,
				"Inicia sesión en este negocio para dar de alta clientes");
		}
		return altas.registrar(id, request == null ? null : request.nombre(), request == null ? null : request.telefono());
	}
}
