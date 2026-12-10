package com.loyaltyaccess;

import com.loyaltyaccess.dto.*;
import com.loyaltyaccess.entity.*;
import com.loyaltyaccess.repository.*;
import com.loyaltyaccess.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OperacionMostradorServiceTests {
    private final TarjetaClienteRepository tarjetas = mock(TarjetaClienteRepository.class);
    private final BusquedaClienteService busqueda = mock(BusquedaClienteService.class);
    private final MovimientoLealtadRepository movimientos = mock(MovimientoLealtadRepository.class);
    private final PremioLealtadRepository premios = mock(PremioLealtadRepository.class);
    private final TarjetaDigitalService digital = mock(TarjetaDigitalService.class);
    private final com.loyaltyaccess.negocio.NegocioRepository negocios = mock(com.loyaltyaccess.negocio.NegocioRepository.class);
    private final OperacionMostradorService servicio = new OperacionMostradorService(tarjetas,busqueda,movimientos,premios,digital,negocios);
    private final TarjetaCliente cliente = new TarjetaCliente();
    private final ProgramaLealtad programa = new ProgramaLealtad("Club", 12, 1, com.loyaltyaccess.entity.TipoAcumulacion.PUNTOS, 1L, new java.math.BigDecimal("10"), 1000, null, null);
    private final String clave = "clave-operacion-123456789";

    @BeforeEach void setup() {
        cliente.setNombre("Ana");cliente.setSaldo(10L);cliente.setNivel("Bronce");
        // TarjetaCliente.id es ID generado: forzar un id con reflexión en test no aporta aquí.
        when(busqueda.encontrar(1L,"ABC12345")).thenReturn(cliente);
        when(tarjetas.bloquear(eq(1L),any())).thenReturn(Optional.of(cliente));
        when(digital.programa(1L)).thenReturn(programa);
        when(movimientos.findByNegocioIdAndClaveIdempotencia(1L,clave)).thenReturn(Optional.empty());
    }
    @Test void compra50DaCincoPuntos() throws Exception {
        var campo = TarjetaCliente.class.getDeclaredField("id"); campo.setAccessible(true); campo.set(cliente, 3L);
        var r = servicio.registrarCompra(1L,new CompraRequest("ABC12345",new BigDecimal("50.00")),clave);
        assertEquals(5L,r.ganados());assertEquals(15L,r.saldo());
        verify(movimientos).save(any(MovimientoLealtad.class));
    }
    @Test void canjeSinSaldoDevuelve409() throws Exception {
        var campo = TarjetaCliente.class.getDeclaredField("id"); campo.setAccessible(true); campo.set(cliente, 3L);
        PremioLealtad premio = new PremioLealtad();premio.setId(7L);premio.setCosto(50L);
        when(premios.findByIdAndNegocioIdAndActivoTrue(7L,1L)).thenReturn(Optional.of(premio));
        when(digital.cumpleNivel("Bronce",null)).thenReturn(true);
        var ex=assertThrows(ResponseStatusException.class,()->servicio.canjear(1L,new CanjeRequest("ABC12345",7L),clave));
        assertEquals(409,ex.getStatusCode().value());
        verify(movimientos,never()).save(any());
    }
    @Test void negocioSuspendidoNoPermiteCompras() {
        when(negocios.findById(any())).thenReturn(java.util.Optional.of(new com.loyaltyaccess.negocio.Negocio("Club", "General", null, com.loyaltyaccess.negocio.EstadoNegocio.SUSPENDIDO, null)));
        var ex=assertThrows(ResponseStatusException.class,()->servicio.registrarCompra(1L,new CompraRequest("ABC12345",new BigDecimal("50")),clave));
        assertEquals(423,ex.getStatusCode().value());
    }
    @Test void dobleEnvioConMismaClaveNoSumaNuevamente() throws Exception {
        var campo = TarjetaCliente.class.getDeclaredField("id"); campo.setAccessible(true); campo.set(cliente, 3L);
        MovimientoLealtad anterior=new MovimientoLealtad(); anterior.setTarjetaId(3L); anterior.setTipo("COMPRA");
        anterior.setMonto(new BigDecimal("50"));anterior.setUnidades(5L);anterior.setSaldoResultante(15L);
        when(movimientos.findByNegocioIdAndClaveIdempotencia(1L,clave)).thenReturn(Optional.of(anterior));
        var r=servicio.registrarCompra(1L,new CompraRequest("ABC12345",new BigDecimal("50")),clave);
        assertEquals(15L,r.saldo());assertEquals(10L,cliente.getSaldo());
        verify(movimientos,never()).save(any());
    }
}
