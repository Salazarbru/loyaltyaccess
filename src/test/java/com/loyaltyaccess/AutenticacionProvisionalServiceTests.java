package com.loyaltyaccess;

import com.loyaltyaccess.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

class AutenticacionProvisionalServiceTests {

    @Test
    void pinCorrectoPermiteEntrarPeroOtroNegocioNo() {
        String hash = HashCredencial.crear("123987".toCharArray());

        AutenticacionProvisionalService auth =
                new AutenticacionProvisionalService("1=" + hash, "");

        String token = auth.entrar(1L, "CAJERO", null, "123987");

        assertTrue(auth.valida(1L, token));
        assertFalse(auth.valida(2L, token));

        auth.cerrar(token);

        assertFalse(auth.valida(1L, token));
    }

    @Test
    void pinIncorrectoNoDaAcceso() {
        String hash = HashCredencial.crear("123987".toCharArray());

        var auth = new AutenticacionProvisionalService("1=" + hash, "");

        assertThrows(
                ResponseStatusException.class,
                () -> auth.entrar(1L, "CAJERO", null, "otro")
        );
    }

    @Test
    void cajeroPuedeOperarPeroNoAdministrarPremios() {
        String hash = HashCredencial.crear("123987".toCharArray());

        var auth = new AutenticacionProvisionalService("1=" + hash, "");
        var acceso = new OperadorAccessService("", auth);

        String token = auth.entrar(1L, "CAJERO", null, "123987");

        assertDoesNotThrow(() -> acceso.verificar(1L, token));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> acceso.verificarDueno(1L, token)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void duenoPuedeAdministrarPremios() {
        String hash = HashCredencial.crear("123987".toCharArray());

        var auth = new AutenticacionProvisionalService(
                "",
                "1|dueno@example.com=" + hash
        );

        var acceso = new OperadorAccessService("", auth);

        String token = auth.entrar(
                1L,
                "DUENO",
                "dueno@example.com",
                "123987"
        );

        assertDoesNotThrow(() -> acceso.verificar(1L, token));
        assertDoesNotThrow(() -> acceso.verificarDueno(1L, token));
    }

    @Test
    void duenoNoPuedeAdministrarOtroNegocio() {
        String hash = HashCredencial.crear("123987".toCharArray());

        var auth = new AutenticacionProvisionalService(
                "",
                "1|dueno@example.com=" + hash
        );

        var acceso = new OperadorAccessService("", auth);

        String token = auth.entrar(
                1L,
                "DUENO",
                "dueno@example.com",
                "123987"
        );

        assertThrows(
                ResponseStatusException.class,
                () -> acceso.verificarDueno(2L, token)
        );
    }

    @Test
    void tokenFijoNoPermiteAdministrarPremios() {
        var acceso = new OperadorAccessService(
                "1=un-token-muy-largo-12345"
        );

        assertDoesNotThrow(
                () -> acceso.verificar(1L, "un-token-muy-largo-12345")
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> acceso.verificarDueno(1L, "un-token-muy-largo-12345")
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }
}
