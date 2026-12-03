package com.loyaltyaccess;

import com.loyaltyaccess.dto.CanjeRequest;
import com.loyaltyaccess.dto.OperacionResponse;
import com.loyaltyaccess.entity.*;
import com.loyaltyaccess.repository.*;
import com.loyaltyaccess.service.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;

class CanjePremioServiceTests {

    private final TarjetaClienteRepository tarjetas =
        mock(TarjetaClienteRepository.class);
    private final BusquedaClienteService busqueda =
        mock(BusquedaClienteService.class);
    private final MovimientoLealtadRepository movimientos =
        mock(MovimientoLealtadRepository.class);
    private final PremioRepository premios =
        mock(PremioRepository.class);
    private final com.loyaltyaccess.negocio.NegocioRepository negocios = mock(com.loyaltyaccess.negocio.NegocioRepository.class);
    private final TarjetaDigitalService digital =
        mock(TarjetaDigitalService.class);

    private final CanjePremioService servicio =
        new CanjePremioService(
            tarjetas, busqueda, movimientos, premios, digital, negocios
        );

    private final TarjetaCliente tarjeta = new TarjetaCliente();
    private final ProgramaLealtad programa = new ProgramaLealtad("Club", 12, 1, com.loyaltyaccess.entity.TipoAcumulacion.PUNTOS, 1L, new java.math.BigDecimal("10"), 1000, null, null);
    private final Premio premio = mock(Premio.class);

    private final String clave = "clave-canje-123456789";
    private final Long negocioId = 1L;
    private final Long tarjetaId = 3L;
    private final Long premioId = 7L;

    @BeforeEach
    void setup() throws Exception {
        var campo = TarjetaCliente.class.getDeclaredField("id");
        campo.setAccessible(true);
        campo.set(tarjeta, tarjetaId);

        tarjeta.setNombre("Ana");
        tarjeta.setSaldo(100L);
        tarjeta.setNivel("Bronce");
        tarjeta.setNegocioId(negocioId);

        when(digital.programa(negocioId)).thenReturn(programa);
        when(busqueda.encontrar(negocioId, "ABC12345"))
            .thenReturn(tarjeta);
        when(tarjetas.bloquear(negocioId, tarjetaId))
            .thenReturn(Optional.of(tarjeta));

        when(movimientos.findByNegocioIdAndClaveIdempotencia(
            negocioId, clave
        )).thenReturn(Optional.empty());

        when(premios.bloquear(premioId, negocioId))
            .thenReturn(Optional.of(premio));

        when(premio.getId()).thenReturn(premioId);
        when(premio.getCostoPuntos()).thenReturn(80L);
        when(premio.getNivelMinimo()).thenReturn(null);
        when(premio.estaDisponible()).thenReturn(true);

        when(digital.cumpleNivel("Bronce", null)).thenReturn(true);
    }

    private OperacionResponse ejecutarCanje() {
        return servicio.canjear(
            negocioId,
            new CanjeRequest("ABC12345", premioId),
            clave
        );
    }

    @Test
    void canjeDe80PuntosDescuentaSaldoYExistencias() {
        OperacionResponse respuesta = ejecutarCanje();

        assertEquals(20L, tarjeta.getSaldo());
        assertEquals(20L, respuesta.saldo());
        assertEquals(-80L, respuesta.ganados());

        verify(premio).reducirExistencias();

        ArgumentCaptor<MovimientoLealtad> captor =
            ArgumentCaptor.forClass(MovimientoLealtad.class);

        verify(movimientos).save(captor.capture());

        MovimientoLealtad guardado = captor.getValue();

        assertInstanceOf(MovimientoCanje.class, guardado);
        assertEquals("CANJE", guardado.getTipo());
        assertEquals(-80L, guardado.getUnidades());
        assertEquals(20L, guardado.getSaldoResultante());
        assertEquals(negocioId, guardado.getNegocioId());
        assertEquals(tarjetaId, guardado.getTarjetaId());
        assertEquals(clave, guardado.getClaveIdempotencia());

        MovimientoCanje canje = (MovimientoCanje) guardado;
        assertSame(premio, canje.getPremio());
    }

    @Test
    void saldoInsuficienteRechazaElCanje() {
        tarjeta.setSaldo(50L);

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            this::ejecutarCanje
        );

        assertEquals(409, ex.getStatusCode().value());
        assertEquals(50L, tarjeta.getSaldo());

        verify(premio, never()).reducirExistencias();
        verify(movimientos, never()).save(any());
    }

    @Test
    void premioVencidoRechazaElCanje() {
        when(premio.estaDisponible()).thenReturn(false);

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            this::ejecutarCanje
        );

        assertEquals(409, ex.getStatusCode().value());
        assertEquals(100L, tarjeta.getSaldo());

        verify(premio, never()).reducirExistencias();
        verify(movimientos, never()).save(any());
    }

    @Test
    void premioSinExistenciasRechazaElCanje() {
        when(premio.estaDisponible()).thenReturn(false);

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            this::ejecutarCanje
        );

        assertEquals(409, ex.getStatusCode().value());
        verify(movimientos, never()).save(any());
    }

    @Test
    void negocioSuspendidoRechazaElCanje() {
        when(negocios.findById(any())).thenReturn(java.util.Optional.of(new com.loyaltyaccess.negocio.Negocio("Club", "General", null, com.loyaltyaccess.negocio.EstadoNegocio.SUSPENDIDO, null)));

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            this::ejecutarCanje
        );

        assertEquals(423, ex.getStatusCode().value());
        assertEquals(100L, tarjeta.getSaldo());

        verify(tarjetas, never()).bloquear(any(), any());
        verify(movimientos, never()).save(any());
    }

    @Test
    void dobleEnvioConLaMismaClaveNoDescuentaDosVeces() {
        MovimientoCanje anterior = new MovimientoCanje(premio);
        anterior.setNegocioId(negocioId);
        anterior.setTarjetaId(tarjetaId);
        anterior.setClaveIdempotencia(clave);
        anterior.setTipo("CANJE");
        anterior.setUnidades(-80L);
        anterior.setSaldoResultante(20L);

        when(movimientos.findByNegocioIdAndClaveIdempotencia(
            negocioId, clave
        )).thenReturn(Optional.of(anterior));

        OperacionResponse respuesta = ejecutarCanje();

        assertEquals(20L, respuesta.saldo());
        assertEquals(-80L, respuesta.ganados());
        assertEquals(100L, tarjeta.getSaldo());

        verify(premios, never()).bloquear(any(), any());
        verify(premio, never()).reducirExistencias();
        verify(movimientos, never()).save(any());
    }
}
