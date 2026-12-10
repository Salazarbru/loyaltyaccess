package com.loyaltyaccess;

import com.loyaltyaccess.controller.OperacionMostradorController;
import com.loyaltyaccess.dto.CanjeRequest;
import com.loyaltyaccess.dto.OperacionResponse;
import com.loyaltyaccess.service.CanjePremioService;
import com.loyaltyaccess.service.OperacionMostradorService;
import com.loyaltyaccess.service.OperadorAccessService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OperacionMostradorControllerTests {

    private OperacionMostradorService operaciones;
    private CanjePremioService canjePremios;
    private OperadorAccessService acceso;
    private OperacionMostradorController controller;

    @BeforeEach
    void configurar() {
        operaciones = mock(OperacionMostradorService.class);
        canjePremios = mock(CanjePremioService.class);
        acceso = mock(OperadorAccessService.class);

        controller = new OperacionMostradorController(
                operaciones,
                canjePremios,
                acceso
        );
    }

    @Test
    void canjeCatalogoValidaAccesoYLlamaAlServicioNuevo() {
        Long negocioId = 1L;
        String token = "token-operador-valido";
        String clave = "clave-canje-123456789";
        CanjeRequest request = new CanjeRequest("ABC12345", 7L);

        OperacionResponse esperado = new OperacionResponse(
                "Premio canjeado", 20L, -80L, "PUNTOS"
        );

        when(canjePremios.canjear(negocioId, request, clave))
                .thenReturn(esperado);

        ResponseEntity<OperacionResponse> respuesta =
                controller.canjePremioCatalogo(
                        negocioId, request, token, clave
                );

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertSame(esperado, respuesta.getBody());
        assertTrue(respuesta.getHeaders().getCacheControl().contains("no-store"));

        verify(acceso).verificar(negocioId, token);
        verify(canjePremios).canjear(negocioId, request, clave);
        verifyNoInteractions(operaciones);
    }

    @Test
    void tokenInvalidoImpideEjecutarElCanjeDelCatalogo() {
        Long negocioId = 1L;
        String token = "token-invalido";
        CanjeRequest request = new CanjeRequest("ABC12345", 7L);

        doThrow(new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Operador no autorizado"
        )).when(acceso).verificar(negocioId, token);

        assertThrows(
                ResponseStatusException.class,
                () -> controller.canjePremioCatalogo(
                        negocioId,
                        request,
                        token,
                        "clave-canje-123456789"
                )
        );

        verify(acceso).verificar(negocioId, token);
        verifyNoInteractions(canjePremios);
        verifyNoInteractions(operaciones);
    }

    @Test
    void canjeAnteriorSigueUsandoElServicioAnterior() {
        Long negocioId = 1L;
        String token = "token-operador-valido";
        String clave = "clave-canje-123456789";
        CanjeRequest request = new CanjeRequest("ABC12345", 7L);

        OperacionResponse esperado = new OperacionResponse(
                "Premio canjeado", 20L, 0L, "PUNTOS"
        );

        when(operaciones.canjear(negocioId, request, clave))
                .thenReturn(esperado);

        ResponseEntity<OperacionResponse> respuesta =
                controller.canje(negocioId, request, token, clave);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertSame(esperado, respuesta.getBody());

        verify(acceso).verificar(negocioId, token);
        verify(operaciones).canjear(negocioId, request, clave);
        verifyNoInteractions(canjePremios);
    }
}
