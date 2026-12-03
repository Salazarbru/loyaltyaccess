package com.loyaltyaccess;

import com.loyaltyaccess.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class AutenticacionProvisionalServiceTests {
    @Test void pinCorrectoPermiteEntrarPeroOtroNegocioNo() {
        String hash=HashCredencial.crear("123987".toCharArray());
        AutenticacionProvisionalService auth=new AutenticacionProvisionalService("1="+hash, "");
        String token=auth.entrar(1L,"CAJERO",null,"123987");
        assertTrue(auth.valida(1L,token)); assertFalse(auth.valida(2L,token));
        auth.cerrar(token); assertFalse(auth.valida(1L,token));
    }
    @Test void pinIncorrectoNoDaAcceso() {
        String hash=HashCredencial.crear("123987".toCharArray());
        var auth=new AutenticacionProvisionalService("1="+hash, "");
        assertThrows(ResponseStatusException.class,()->auth.entrar(1L,"CAJERO",null,"otro"));
    }
}
