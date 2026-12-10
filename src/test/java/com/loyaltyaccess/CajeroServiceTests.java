package com.loyaltyaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.loyaltyaccess.config.PasswordConfig;
import com.loyaltyaccess.dto.CajeroRequest;
import com.loyaltyaccess.entity.Cajero;
import com.loyaltyaccess.negocio.NegocioService;
import com.loyaltyaccess.repository.CajeroRepository;
import com.loyaltyaccess.service.CajeroService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

/** B18: cajeros por negocio con PIN guardado como hash (RF19, RNF6). */
class CajeroServiceTests {

	private final CajeroRepository cajeros = mock(CajeroRepository.class);
	private final NegocioService negocios = mock(NegocioService.class);
	private final PasswordEncoder encoder = new PasswordConfig().passwordEncoder();
	private final CajeroService servicio = new CajeroService(cajeros, negocios, encoder);

	@Test
	void creaCajeroConPinHasheadoYDelNegocio() {
		when(cajeros.save(any(Cajero.class))).thenAnswer(i -> {
			Cajero c = i.getArgument(0);
			ReflectionTestUtils.setField(c, "id", 4L);
			return c;
		});
		var r = servicio.crear(1L, new CajeroRequest("Luis", "1234"));
		assertEquals("Luis", r.nombre());
		assertTrue(r.activo());

		ArgumentCaptor<Cajero> captor = ArgumentCaptor.forClass(Cajero.class);
		org.mockito.Mockito.verify(cajeros).save(captor.capture());
		Cajero guardado = captor.getValue();
		assertEquals(1L, guardado.getNegocioId());
		assertNotEquals("1234", guardado.getPinHash());
		assertTrue(encoder.matches("1234", guardado.getPinHash()));
	}

	@Test
	void rechazaPinQueNoEsDeCuatroASeisDigitos() {
		for (String pin : new String[] {"12a4", "123", "1234567", ""}) {
			ResponseStatusException e = assertThrows(ResponseStatusException.class,
				() -> servicio.crear(1L, new CajeroRequest("Luis", pin)), pin);
			assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
		}
	}

	@Test
	void desactivaSoloCajerosDelNegocio() {
		Cajero c = new Cajero();
		ReflectionTestUtils.setField(c, "id", 4L);
		c.setNombre("Luis");
		c.setNegocioId(1L);
		c.setActivo(true);
		when(cajeros.findByIdAndNegocioId(4L, 1L)).thenReturn(Optional.of(c));
		when(cajeros.save(any(Cajero.class))).thenAnswer(i -> i.getArgument(0));

		var r = servicio.cambiarEstado(1L, 4L, false);
		assertFalse(r.activo());

		when(cajeros.findByIdAndNegocioId(4L, 2L)).thenReturn(Optional.empty());
		ResponseStatusException e = assertThrows(ResponseStatusException.class,
			() -> servicio.cambiarEstado(2L, 4L, false));
		assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
	}
}
