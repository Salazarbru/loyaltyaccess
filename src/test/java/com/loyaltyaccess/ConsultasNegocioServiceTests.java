package com.loyaltyaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.loyaltyaccess.dto.ClienteFrecuente;
import com.loyaltyaccess.dto.ClienteInactivo;
import com.loyaltyaccess.dto.MovimientoResumen;
import com.loyaltyaccess.entity.MovimientoLealtad;
import com.loyaltyaccess.entity.TarjetaCliente;
import com.loyaltyaccess.repository.MovimientoLealtadRepository;
import com.loyaltyaccess.repository.TarjetaClienteRepository;
import com.loyaltyaccess.service.ConsultasNegocioService;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

class ConsultasNegocioServiceTests {

	private static final Instant AHORA = Instant.parse("2026-12-01T12:00:00Z");

	private final MovimientoLealtadRepository movimientos = mock(MovimientoLealtadRepository.class);
	private final TarjetaClienteRepository tarjetas = mock(TarjetaClienteRepository.class);
	private final ConsultasNegocioService servicio = new ConsultasNegocioService(movimientos, tarjetas);

	private MovimientoLealtad mov(String tipo, long tarjetaId, Instant fecha) {
		MovimientoLealtad m = new MovimientoLealtad();
		m.setTipo(tipo);
		m.setTarjetaId(tarjetaId);
		m.setUnidades(1L);
		m.setSaldoResultante(1L);
		m.setFecha(fecha);
		return m;
	}

	private TarjetaCliente tarjeta(long id, String nombre) {
		TarjetaCliente t = new TarjetaCliente();
		ReflectionTestUtils.setField(t, "id", id);
		t.setNombre(nombre);
		return t;
	}

	@Test
	void historialFiltraPorTipo() {
		when(movimientos.findByNegocioIdOrderByFechaDesc(1L)).thenReturn(List.of(
			mov("COMPRA", 1L, AHORA), mov("CANJE", 1L, AHORA), mov("COMPRA", 2L, AHORA)));
		List<MovimientoResumen> r = servicio.historial(1L, "compra", 100);
		assertEquals(2, r.size());
		assertEquals(List.of("COMPRA", "COMPRA"), r.stream().map(MovimientoResumen::tipo).toList());
	}

	@Test
	void historialRespetaElLimite() {
		when(movimientos.findByNegocioIdOrderByFechaDesc(1L)).thenReturn(List.of(
			mov("COMPRA", 1L, AHORA), mov("COMPRA", 1L, AHORA), mov("COMPRA", 1L, AHORA)));
		assertEquals(2, servicio.historial(1L, null, 2).size());
	}

	@Test
	void frecuentesCuentaComprasDentroDelPeriodoYOrdena() {
		when(movimientos.findByNegocioIdOrderByFechaDesc(1L)).thenReturn(List.of(
			mov("COMPRA", 1L, AHORA), mov("COMPRA", 2L, AHORA), mov("COMPRA", 2L, AHORA),
			mov("COMPRA", 2L, AHORA.minus(Duration.ofDays(90))), // fuera de 30 días
			mov("CANJE", 1L, AHORA)));                           // los canjes no cuentan como visitas
		when(tarjetas.findByNegocioId(1L)).thenReturn(List.of(tarjeta(1L, "Ana"), tarjeta(2L, "Luis")));

		List<ClienteFrecuente> r = servicio.frecuentes(1L, 30, 10, AHORA);

		assertEquals(2, r.size());
		assertEquals(2L, r.get(0).tarjetaId());
		assertEquals(2L, r.get(0).compras());
		assertEquals("Luis", r.get(0).nombre());
		assertEquals(1L, r.get(1).compras());
	}

	@Test
	void inactivosIncluyeNuncaActivosYVencidos() {
		when(movimientos.findByNegocioIdOrderByFechaDesc(1L)).thenReturn(List.of(
			mov("COMPRA", 1L, AHORA),                                  // reciente: activa
			mov("COMPRA", 2L, AHORA.minus(Duration.ofDays(100)))));    // inactiva
		when(tarjetas.findByNegocioId(1L)).thenReturn(List.of(
			tarjeta(1L, "Ana"), tarjeta(2L, "Luis"), tarjeta(3L, "Mia")));

		List<ClienteInactivo> r = servicio.inactivos(1L, 60, AHORA);

		assertEquals(List.of(2L, 3L), r.stream().map(ClienteInactivo::tarjetaId).toList());
		assertNull(r.get(1).ultimaActividad());
	}

	@Test
	void validaRangos() {
		ResponseStatusException e = assertThrows(ResponseStatusException.class,
			() -> servicio.historial(1L, null, 0));
		assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
		assertThrows(ResponseStatusException.class, () -> servicio.frecuentes(1L, 0, 10, AHORA));
		assertThrows(ResponseStatusException.class, () -> servicio.inactivos(1L, 99999, AHORA));
	}
}
