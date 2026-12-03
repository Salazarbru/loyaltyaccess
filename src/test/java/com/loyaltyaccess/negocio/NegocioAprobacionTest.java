package com.loyaltyaccess.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

/** B06: un negocio nuevo queda pendiente y solo el administrador lo aprueba. */
class NegocioAprobacionTest {

	private final NegocioRepository repo = mock(NegocioRepository.class);
	private final NegocioService servicio = new NegocioService(repo);

	@Test
	void negocioNuevoQuedaPendienteYSeAprueba() {
		when(repo.save(any(Negocio.class))).thenAnswer(i -> {
			Negocio n = i.getArgument(0);
			ReflectionTestUtils.setField(n, "id", 1L);
			return n;
		});
		Negocio creado = servicio.crear("Café Centro", "Cafetería");
		assertEquals(EstadoNegocio.PENDIENTE, creado.getEstado());

		when(repo.findById(1L)).thenReturn(Optional.of(creado));
		NegocioService.RespuestaNegocio aprobado = servicio.aprobar(1L);
		assertEquals(EstadoNegocio.ACTIVO, aprobado.estado());
	}

	@Test
	void noSeApruebaDosVeces() {
		Negocio activo = new Negocio("Café", "Cafetería", null, EstadoNegocio.ACTIVO, null);
		when(repo.findById(1L)).thenReturn(Optional.of(activo));
		ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> servicio.aprobar(1L));
		assertEquals(HttpStatus.CONFLICT, e.getStatusCode());
	}
}
