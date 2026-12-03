package com.loyaltyaccess.security;

import com.loyaltyaccess.api.error.ApiErrorResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ApiErrorResponseTest {
    @Test
    void conservaFormatoUnicoYDetallesInmutables() {
        ApiErrorResponse response = new ApiErrorResponse(400, "Solicitud inválida", List.of("correo: inválido"));
        assertEquals(400, response.codigo());
        assertEquals("Solicitud inválida", response.mensaje());
        assertEquals(List.of("correo: inválido"), response.detalles());
        assertNotNull(response.timestamp());
        assertThrows(UnsupportedOperationException.class, () -> response.detalles().add("otro"));
    }
}
