package com.loyaltyaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.loyaltyaccess.dto.AnulacionCanjeResponse;
import com.loyaltyaccess.entity.MovimientoLealtad;
import com.loyaltyaccess.entity.TarjetaCliente;
import com.loyaltyaccess.repository.MovimientoLealtadRepository;
import com.loyaltyaccess.repository.TarjetaClienteRepository;
import com.loyaltyaccess.service.ReversionCanjeService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

class ReversionCanjeServiceTests {

	private final MovimientoLealtadRepository movimientos = mock(MovimientoLealtadRepository.class);
	private final TarjetaClienteRepository tarjetas = mock(TarjetaClienteRepository.class);
	private final ReversionCanjeService servicio = new ReversionCanjeService(movimientos, tarjetas);

	private TarjetaCliente tarjeta(long saldo) {
		TarjetaCliente t = new TarjetaCliente();
		ReflectionTestUtils.setField(t, "id", 7L);
		t.setNegocioId(1L);
		t.setSaldo(saldo);
		return t;
	}

	private MovimientoLealtad canje(long id, long costo) {
		MovimientoLealtad m = new MovimientoLealtad();
		ReflectionTestUtils.setField(m, "id", id);
		m.setNegocioId(1L);
		m.setTarjetaId(7L);
		m.setTipo("CANJE");
		m.setUnidades(-costo);
		m.setPremioId(3L);
		return m;
	}

	@Test
	void revierteCanjeYDevuelvePuntos() {
		TarjetaCliente t = tarjeta(20L);
		when(movimientos.findByNegocioIdAndId(1L, 50L)).thenReturn(Optional.of(canje(50L, 30L)));
		when(movimientos.existsByNegocioIdAndMovimientoOriginalId(1L, 50L)).thenReturn(false);
		when(tarjetas.bloquear(1L, 7L)).thenReturn(Optional.of(t));
		when(movimientos.save(any(MovimientoLealtad.class))).thenAnswer(i -> {
			MovimientoLealtad m = i.getArgument(0);
			ReflectionTestUtils.setField(m, "id", 51L);
			return m;
		});

		AnulacionCanjeResponse r = servicio.revertir(1L, 50L, "  canje duplicado  ");

		assertEquals(50L, r.movimientoOriginalId());
		assertEquals(51L, r.anulacionId());
		assertEquals(50L, r.saldoResultante());
		assertEquals(30L, r.unidadesDevueltas());
		assertEquals(50L, t.getSaldo());
	}

	@Test
	void anulacionGuardaMotivoYReferenciaAlOriginal() {
		when(movimientos.findByNegocioIdAndId(1L, 50L)).thenReturn(Optional.of(canje(50L, 10L)));
		when(movimientos.existsByNegocioIdAndMovimientoOriginalId(1L, 50L)).thenReturn(false);
		when(tarjetas.bloquear(1L, 7L)).thenReturn(Optional.of(tarjeta(0L)));
		when(movimientos.save(any(MovimientoLealtad.class))).thenAnswer(i -> i.getArgument(0));

		servicio.revertir(1L, 50L, "error de cajero");

		org.mockito.ArgumentCaptor<MovimientoLealtad> captor = org.mockito.ArgumentCaptor.forClass(MovimientoLealtad.class);
		verify(movimientos).save(captor.capture());
		MovimientoLealtad a = captor.getValue();
		assertEquals("ANULACION", a.getTipo());
		assertEquals(50L, a.getMovimientoOriginalId());
		assertEquals("error de cajero", a.getMotivo());
	}

	@Test
	void sinMotivoSeRechaza() {
		ResponseStatusException e = assertThrows(ResponseStatusException.class,
			() -> servicio.revertir(1L, 50L, "   "));
		assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
		verify(movimientos, never()).save(any());
	}

	@Test
	void soloSeRevierteUnCanje() {
		MovimientoLealtad compra = canje(50L, 10L);
		compra.setTipo("COMPRA");
		when(movimientos.findByNegocioIdAndId(1L, 50L)).thenReturn(Optional.of(compra));
		ResponseStatusException e = assertThrows(ResponseStatusException.class,
			() -> servicio.revertir(1L, 50L, "motivo"));
		assertEquals(HttpStatus.CONFLICT, e.getStatusCode());
	}

	@Test
	void noSeRevierteDosVeces() {
		when(movimientos.findByNegocioIdAndId(1L, 50L)).thenReturn(Optional.of(canje(50L, 10L)));
		when(movimientos.existsByNegocioIdAndMovimientoOriginalId(1L, 50L)).thenReturn(true);
		ResponseStatusException e = assertThrows(ResponseStatusException.class,
			() -> servicio.revertir(1L, 50L, "motivo"));
		assertEquals(HttpStatus.CONFLICT, e.getStatusCode());
		verify(movimientos, never()).save(any());
	}

	@Test
	void movimientoDeOtroNegocioNoSeEncuentra() {
		when(movimientos.findByNegocioIdAndId(2L, 50L)).thenReturn(Optional.empty());
		ResponseStatusException e = assertThrows(ResponseStatusException.class,
			() -> servicio.revertir(2L, 50L, "motivo"));
		assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
	}
}
