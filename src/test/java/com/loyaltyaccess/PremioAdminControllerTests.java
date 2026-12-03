package com.loyaltyaccess;

import com.loyaltyaccess.dto.PremioAdminRequest;
import com.loyaltyaccess.dto.PremioAdminResponse;
import com.loyaltyaccess.controller.PremioAdminController;
import com.loyaltyaccess.service.AutenticacionProvisionalService;
import com.loyaltyaccess.service.HashCredencial;
import com.loyaltyaccess.service.OperadorAccessService;
import com.loyaltyaccess.service.PremioAdminService;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PremioAdminControllerTests {

    private PremioAdminResponse respuestaEjemplo() {
        return new PremioAdminResponse(
                10L,
                "PRODUCTO",
                "Producto de prueba",
                80L,
                5,
                LocalDate.of(2099, 12, 31),
                null,
                true,
                true,
                "Artículo",
                null,
                null
        );
    }

    @Test
    void duenoPuedeConsultarElCatalogo() {
        String hash = HashCredencial.crear("123987".toCharArray());

        var auth = new AutenticacionProvisionalService(
                "",
                "1|dueno@example.com=" + hash
        );

        var acceso = new OperadorAccessService("", auth);
        var servicio = mock(PremioAdminService.class);
        var controlador = new PremioAdminController(servicio, acceso);

        String token = auth.entrar(
                1L,
                "DUENO",
                "dueno@example.com",
                "123987"
        );

        when(servicio.listar(1L))
                .thenReturn(List.of(respuestaEjemplo()));

        var respuesta = controlador.listar(1L, token);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(1, respuesta.getBody().size());

        verify(servicio).listar(1L);
    }

    @Test
    void cajeroNoPuedeConsultarElCatalogoAdministrativo() {
        String hash = HashCredencial.crear("123987".toCharArray());

        var auth = new AutenticacionProvisionalService(
                "1=" + hash,
                ""
        );

        var acceso = new OperadorAccessService("", auth);
        var servicio = mock(PremioAdminService.class);
        var controlador = new PremioAdminController(servicio, acceso);

        String token = auth.entrar(
                1L,
                "CAJERO",
                null,
                "123987"
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controlador.listar(1L, token)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verifyNoInteractions(servicio);
    }

    @Test
    void duenoPuedeCrearUnPremio() {
        String hash = HashCredencial.crear("123987".toCharArray());

        var auth = new AutenticacionProvisionalService(
                "",
                "1|dueno@example.com=" + hash
        );

        var acceso = new OperadorAccessService("", auth);
        var servicio = mock(PremioAdminService.class);
        var controlador = new PremioAdminController(servicio, acceso);

        String token = auth.entrar(
                1L,
                "DUENO",
                "dueno@example.com",
                "123987"
        );

        PremioAdminRequest request = new PremioAdminRequest(
                "PRODUCTO",
                "Producto",
                80L,
                5,
                LocalDate.of(2099, 12, 31),
                null,
                "Artículo",
                null,
                null
        );

        when(servicio.crear(1L, request))
                .thenReturn(respuestaEjemplo());

        var respuesta = controlador.crear(1L, token, request);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());

        verify(servicio).crear(1L, request);
    }

    @Test
    void tokenDeDuenoNoPermiteAdministrarOtroNegocio() {
        String hash = HashCredencial.crear("123987".toCharArray());

        var auth = new AutenticacionProvisionalService(
                "",
                "1|dueno@example.com=" + hash
        );

        var acceso = new OperadorAccessService("", auth);
        var servicio = mock(PremioAdminService.class);
        var controlador = new PremioAdminController(servicio, acceso);

        String token = auth.entrar(
                1L,
                "DUENO",
                "dueno@example.com",
                "123987"
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controlador.listar(2L, token)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verifyNoInteractions(servicio);
    }
}
