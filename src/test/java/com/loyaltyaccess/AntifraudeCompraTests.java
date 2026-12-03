package com.loyaltyaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.loyaltyaccess.dto.CompraRequest;
import com.loyaltyaccess.entity.MovimientoLealtad;
import com.loyaltyaccess.entity.ProgramaLealtad;
import com.loyaltyaccess.entity.TarjetaCliente;
import com.loyaltyaccess.entity.TipoAcumulacion;
import com.loyaltyaccess.negocio.NegocioRepository;
import com.loyaltyaccess.repository.MovimientoLealtadRepository;
import com.loyaltyaccess.repository.PremioLealtadRepository;
import com.loyaltyaccess.repository.TarjetaClienteRepository;
import com.loyaltyaccess.service.BusquedaClienteService;
import com.loyaltyaccess.service.OperacionMostradorService;
import com.loyaltyaccess.service.TarjetaDigitalService;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

/** B17: antifraude por intervalo mínimo entre compras (RF18). El intervalo se configura en horas. */
class AntifraudeCompraTests {

	private final TarjetaClienteRepository tarjetas = mock(TarjetaClienteRepository.class);
	private final BusquedaClienteService busqueda = mock(BusquedaClienteService.class);
	private final MovimientoLealtadRepository movimientos = mock(MovimientoLealtadRepository.class);
	private final PremioLealtadRepository premios = mock(PremioLealtadRepository.class);
	private final TarjetaDigitalService digital = mock(TarjetaDigitalService.class);
	private final NegocioRepository negocios = mock(NegocioRepository.class);
	private final OperacionMostradorService servicio =
		new OperacionMostradorService(tarjetas, busqueda, movimientos, premios, digital, negocios);

	private final ProgramaLealtad programa = new ProgramaLealtad("Club", 12, 2, TipoAcumulacion.PUNTOS,
		1L, new BigDecimal("10"), 1000, null, null);
	private final TarjetaCliente cliente = new TarjetaCliente();
	private final String clave = "clave-operacion-123456789";

	AntifraudeCompraTests() {
		ReflectionTestUtils.setField(cliente, "id", 3L);
		cliente.setNombre("Ana");
		cliente.setSaldo(10L);
		cliente.setNivel("Bronce");
		when(busqueda.encontrar(1L, "ABC12345")).thenReturn(cliente);
		when(tarjetas.bloquear(eq(1L), any())).thenReturn(Optional.of(cliente));
		when(digital.programa(1L)).thenReturn(programa);
		when(movimientos.findByNegocioIdAndClaveIdempotencia(1L, clave)).thenReturn(Optional.empty());
	}

	private MovimientoLealtad compraHace(Duration antes) {
		MovimientoLealtad m = new MovimientoLealtad();
		m.setTipo("COMPRA");
		m.setFecha(Instant.now().minus(antes));
		return m;
	}

	@Test
	void rechazaSegundaCompraDentroDelIntervalo() {
		when(movimientos.findFirstByNegocioIdAndTarjetaIdAndTipoOrderByFechaDesc(1L, 3L, "COMPRA"))
			.thenReturn(Optional.of(compraHace(Duration.ofMinutes(30))));
		ResponseStatusException e = assertThrows(ResponseStatusException.class,
			() -> servicio.registrarCompra(1L, new CompraRequest("ABC12345", new BigDecimal("50.00")), clave));
		assertEquals(HttpStatus.CONFLICT, e.getStatusCode());
		verify(movimientos, never()).save(any());
	}

	@Test
	void aceptaCompraCuandoYaPasóElIntervalo() {
		when(movimientos.findFirstByNegocioIdAndTarjetaIdAndTipoOrderByFechaDesc(1L, 3L, "COMPRA"))
			.thenReturn(Optional.of(compraHace(Duration.ofHours(3))));
		var r = servicio.registrarCompra(1L, new CompraRequest("ABC12345", new BigDecimal("50.00")), clave);
		assertEquals(5L, r.ganados());
		verify(movimientos).save(any(MovimientoLealtad.class));
	}
}
