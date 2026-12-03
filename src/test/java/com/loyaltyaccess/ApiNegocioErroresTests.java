package com.loyaltyaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.loyaltyaccess.controller.ApiErrorHandler;
import com.loyaltyaccess.negocio.NegocioNoEncontradoException;
import com.loyaltyaccess.negocio.NegocioSuspendidoException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

/** Los errores de negocio no deben llegar como 500 (B31). */
class ApiNegocioErroresTests {

	private final ApiErrorHandler handler = new ApiErrorHandler();

	@Test
	void negocioInexistenteEs404() {
		assertEquals(HttpStatus.NOT_FOUND,
			handler.manejarNegocioNoEncontrado(new NegocioNoEncontradoException("x")).getStatusCode());
	}

	@Test
	void negocioNoActivoEsLocked() {
		assertEquals(HttpStatus.LOCKED,
			handler.manejarNegocioNoActivo(new NegocioSuspendidoException("x")).getStatusCode());
	}
}
