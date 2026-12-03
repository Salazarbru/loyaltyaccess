package com.loyaltyaccess.controller;

import com.loyaltyaccess.dto.AnulacionCanjeResponse;
import com.loyaltyaccess.dto.AnulacionRequest;
import com.loyaltyaccess.service.ReversionCanjeService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Reversión de canjes del negocio (HU-06). La autenticación de dueño/administrador
 * llega con B05/B30; hasta entonces sigue el mismo criterio que el resto de la API.
 */
@RestController
@RequestMapping("/api/negocios/{id}/movimientos")
public class ReversionCanjeController {

	private final ReversionCanjeService reversiones;

	public ReversionCanjeController(ReversionCanjeService reversiones) {
		this.reversiones = reversiones;
	}

	@PostMapping("/{movimientoId}/anulacion")
	public AnulacionCanjeResponse anular(@PathVariable Long id, @PathVariable Long movimientoId,
			@RequestBody AnulacionRequest request) {
		return reversiones.revertir(id, movimientoId, request == null ? null : request.motivo());
	}
}
