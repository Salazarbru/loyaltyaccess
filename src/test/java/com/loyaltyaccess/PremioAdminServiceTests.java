package com.loyaltyaccess;

import com.loyaltyaccess.dto.PremioAdminRequest;
import com.loyaltyaccess.dto.PremioAdminResponse;
import com.loyaltyaccess.entity.Premio;
import com.loyaltyaccess.entity.PremioProducto;
import com.loyaltyaccess.entity.PremioDescPorcentaje;
import com.loyaltyaccess.entity.PremioDescMonto;
import com.loyaltyaccess.repository.PremioRepository;
import com.loyaltyaccess.service.PremioAdminService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PremioAdminServiceTests {

    private PremioRepository premios;
    private PremioAdminService servicio;

    private final LocalDate vigencia =
            LocalDate.of(2099, 12, 31);

    @BeforeEach
    void configurar() {
        premios = mock(PremioRepository.class);
        servicio = new PremioAdminService(premios);

        when(premios.save(any(Premio.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    private PremioAdminRequest productoRequest() {
        return new PremioAdminRequest(
                "PRODUCTO",
                "  Producto de prueba  ",
                80L,
                5,
                vigencia,
                "ORO",
                "  Producto físico  ",
                null,
                null
        );
    }

    private PremioAdminRequest porcentajeRequest() {
        return new PremioAdminRequest(
                "DESCUENTO_PORCENTAJE",
                "Descuento porcentual",
                100L,
                10,
                vigencia,
                null,
                null,
                new BigDecimal("15.50"),
                null
        );
    }

    private PremioAdminRequest montoRequest() {
        return new PremioAdminRequest(
                "DESCUENTO_MONTO",
                "Descuento fijo",
                120L,
                8,
                vigencia,
                null,
                null,
                null,
                new BigDecimal("50.00")
        );
    }

    @Test
    void crearPremiosDeLosTresTipos() {
        PremioAdminResponse producto =
                servicio.crear(1L, productoRequest());

        PremioAdminResponse porcentaje =
                servicio.crear(1L, porcentajeRequest());

        PremioAdminResponse monto =
                servicio.crear(1L, montoRequest());

        assertEquals("PRODUCTO", producto.tipo());
        assertEquals("Producto de prueba", producto.nombre());
        assertEquals("Producto físico", producto.producto());
        assertEquals(80L, producto.costoPuntos());

        assertEquals("DESCUENTO_PORCENTAJE", porcentaje.tipo());
        assertEquals(new BigDecimal("15.50"), porcentaje.porcentaje());

        assertEquals("DESCUENTO_MONTO", monto.tipo());
        assertEquals(new BigDecimal("50.00"), monto.monto());

        verify(premios, times(3)).save(any(Premio.class));
    }

    @Test
    void listarDevuelveLosPremiosDelNegocio() {
        PremioProducto premio = new PremioProducto(
                1L,
                "Producto",
                80L,
                5,
                vigencia,
                null,
                "Producto físico"
        );

        when(premios.findByNegocioId(1L))
                .thenReturn(List.of(premio));

        List<PremioAdminResponse> resultado =
                servicio.listar(1L);

        assertEquals(1, resultado.size());
        assertEquals("Producto", resultado.get(0).nombre());
        assertEquals("PRODUCTO", resultado.get(0).tipo());

        verify(premios).findByNegocioId(1L);
    }

    @Test
    void actualizarModificaLosDatosDelPremio() {
        PremioProducto premio = new PremioProducto(
                1L,
                "Nombre anterior",
                80L,
                5,
                vigencia,
                null,
                "Producto anterior"
        );

        when(premios.findByIdAndNegocioId(10L, 1L))
                .thenReturn(Optional.of(premio));

        PremioAdminRequest request = new PremioAdminRequest(
                "PRODUCTO",
                "Nombre nuevo",
                120L,
                9,
                vigencia,
                "PLATINO",
                "Producto nuevo",
                null,
                null
        );

        PremioAdminResponse resultado =
                servicio.actualizar(1L, 10L, request);

        assertEquals("Nombre nuevo", resultado.nombre());
        assertEquals(120L, resultado.costoPuntos());
        assertEquals(9, resultado.existencias());
        assertEquals("PLATINO", resultado.nivelMinimo());
        assertEquals("Producto nuevo", resultado.producto());

        verify(premios).save(premio);
    }

    @Test
    void cambiarEstadoDesactivaYActivaUnPremio() {
        PremioProducto premio = new PremioProducto(
                1L,
                "Producto",
                80L,
                5,
                vigencia,
                null,
                "Producto físico"
        );

        when(premios.findByIdAndNegocioId(10L, 1L))
                .thenReturn(Optional.of(premio));

        PremioAdminResponse desactivado =
                servicio.cambiarEstado(1L, 10L, false);

        assertFalse(desactivado.activo());
        assertFalse(desactivado.disponible());

        PremioAdminResponse activado =
                servicio.cambiarEstado(1L, 10L, true);

        assertTrue(activado.activo());
        assertTrue(activado.disponible());

        verify(premios, times(2)).save(premio);
    }

    @Test
    void rechazaCostoEnPuntosNoPositivo() {
        PremioAdminRequest request = new PremioAdminRequest(
                "PRODUCTO", "Producto", 0L, 5,
                vigencia, null, "Artículo", null, null
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> servicio.crear(1L, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(premios, never()).save(any(Premio.class));
    }

    @Test
    void rechazaExistenciasNegativas() {
        PremioAdminRequest request = new PremioAdminRequest(
                "PRODUCTO", "Producto", 80L, -1,
                vigencia, null, "Artículo", null, null
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> servicio.crear(1L, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void rechazaPorcentajeFueraDeRango() {
        PremioAdminRequest request = new PremioAdminRequest(
                "DESCUENTO_PORCENTAJE",
                "Descuento",
                80L,
                5,
                vigencia,
                null,
                null,
                new BigDecimal("101"),
                null
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> servicio.crear(1L, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void rechazaMontoNoPositivo() {
        PremioAdminRequest request = new PremioAdminRequest(
                "DESCUENTO_MONTO",
                "Descuento",
                80L,
                5,
                vigencia,
                null,
                null,
                null,
                BigDecimal.ZERO
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> servicio.crear(1L, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void rechazaTipoDePremioDesconocido() {
        PremioAdminRequest request = new PremioAdminRequest(
                "OTRO_TIPO",
                "Premio",
                80L,
                5,
                vigencia,
                null,
                null,
                null,
                null
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> servicio.crear(1L, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void noPermiteCambiarElTipoDeUnPremioExistente() {
        PremioProducto premio = new PremioProducto(
                1L,
                "Producto",
                80L,
                5,
                vigencia,
                null,
                "Artículo"
        );

        when(premios.findByIdAndNegocioId(10L, 1L))
                .thenReturn(Optional.of(premio));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> servicio.actualizar(1L, 10L, porcentajeRequest())
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(premios, never()).save(any(Premio.class));
    }

    @Test
    void noPermiteModificarPremioDeOtroNegocio() {
        when(premios.findByIdAndNegocioId(10L, 1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> servicio.cambiarEstado(1L, 10L, false)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(premios, never()).save(any(Premio.class));
    }

    @Test
    void rechazaIdentificadorDeNegocioInvalido() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> servicio.listar(0L)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(premios);
    }
}
