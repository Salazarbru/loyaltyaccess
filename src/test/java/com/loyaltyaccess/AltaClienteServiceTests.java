package com.loyaltyaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.loyaltyaccess.entity.TarjetaCliente;
import com.loyaltyaccess.negocio.NegocioService;
import com.loyaltyaccess.repository.TarjetaClienteRepository;
import com.loyaltyaccess.service.AltaClienteService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

/** B10: alta de cliente con tarjeta, códigos aleatorios y sin datos personales en el código. */
class AltaClienteServiceTests {

	private final TarjetaClienteRepository tarjetas = mock(TarjetaClienteRepository.class);
	private final NegocioService negocios = mock(NegocioService.class);
	private final AltaClienteService servicio = new AltaClienteService(tarjetas, negocios);

	AltaClienteServiceTests() {
		when(tarjetas.save(any(TarjetaCliente.class))).thenAnswer(i -> {
			TarjetaCliente t = i.getArgument(0);
			ReflectionTestUtils.setField(t, "id", 9L);
			return t;
		});
	}

	@Test
	void registraClienteConCodigosUnicosYNegocioActivo() {
		var r = servicio.registrar(1L, "  Ana López ", "+52 999-123-4567");
		assertEquals(9L, r.tarjetaId());
		assertEquals("Ana López", r.nombre());
		assertEquals(8, r.codigoCorto().length());
		assertEquals(24, r.codigoQr().length());
		assertTrue(r.codigoCorto().matches("[A-HJ-NP-Z2-9]+"));
		assertTrue(!r.codigoQr().contains("9991234567") && !r.codigoQr().contains("Ana"));
		verify(negocios).validarOperacionActiva(1L);
	}

	@Test
	void rechazaTelefonoInvalido() {
		ResponseStatusException e = assertThrows(ResponseStatusException.class,
			() -> servicio.registrar(1L, "Ana", "no-es-telefono"));
		assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
	}

	@Test
	void rechazaTelefonoRepetidoEnElNegocio() {
		when(tarjetas.existsByNegocioIdAndTelefono(1L, "5551234567")).thenReturn(true);
		ResponseStatusException e = assertThrows(ResponseStatusException.class,
			() -> servicio.registrar(1L, "Ana", "555-123-4567"));
		assertEquals(HttpStatus.CONFLICT, e.getStatusCode());
	}

	@Test
	void rechazaNombreVacio() {
		ResponseStatusException e = assertThrows(ResponseStatusException.class,
			() -> servicio.registrar(1L, "   ", "5551234567"));
		assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
	}
}
