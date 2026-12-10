package com.loyaltyaccess.controller;

import com.loyaltyaccess.dto.CajeroRequest;
import com.loyaltyaccess.dto.CajeroResponse;
import com.loyaltyaccess.service.CajeroService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Cajeros del negocio (RF19). La validación del PIN al operar sigue en el acceso de operador (B05). */
@RestController
@RequestMapping("/api/negocios/{id}/cajeros")
public class CajeroController {

	private final CajeroService cajeros;
	private final com.loyaltyaccess.service.AutenticacionProvisionalService auth;

	public CajeroController(CajeroService cajeros, com.loyaltyaccess.service.AutenticacionProvisionalService auth) {
		this.cajeros = cajeros;
		this.auth = auth;
	}

	private void exigirDueno(Long id, String token) {
		if (!auth.esDueno(id, token)) {
			throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,
				"Solo el dueño del negocio puede administrar cajeros");
		}
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CajeroResponse crear(@PathVariable Long id, @RequestBody CajeroRequest request,
			@RequestHeader(value = "X-Operador-Token", required = false) String token) {
		exigirDueno(id, token);
		return cajeros.crear(id, request);
	}

	@GetMapping
	public List<CajeroResponse> listar(@PathVariable Long id,
			@RequestHeader(value = "X-Operador-Token", required = false) String token) {
		exigirDueno(id, token);
		return cajeros.listar(id);
	}

	@PatchMapping("/{cajeroId}/desactivar")
	public CajeroResponse desactivar(@PathVariable Long id, @PathVariable Long cajeroId,
			@RequestHeader(value = "X-Operador-Token", required = false) String token) {
		exigirDueno(id, token);
		return cajeros.cambiarEstado(id, cajeroId, false);
	}

	@PatchMapping("/{cajeroId}/activar")
	public CajeroResponse activar(@PathVariable Long id, @PathVariable Long cajeroId,
			@RequestHeader(value = "X-Operador-Token", required = false) String token) {
		exigirDueno(id, token);
		return cajeros.cambiarEstado(id, cajeroId, true);
	}
}
