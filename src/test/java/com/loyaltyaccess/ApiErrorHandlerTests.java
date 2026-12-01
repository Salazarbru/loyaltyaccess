package com.loyaltyaccess;

import com.loyaltyaccess.controller.ApiErrorHandler;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

class ApiErrorHandlerTests {

    private final ApiErrorHandler handler = new ApiErrorHandler();

    @Test
    void violacionDeIntegridadDevuelve409SinExponerDetalles() {
        var exception = new DataIntegrityViolationException(
                "duplicate key value violates unique constraint secret_constraint"
        );

        var response = handler.manejarIntegridad(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(
                "La operación entra en conflicto con un registro existente o con una restricción de datos",
                response.getBody().get("mensaje")
        );
        assertFalse(response.getBody().toString().contains("secret_constraint"));
        assertNotNull(response.getHeaders().getCacheControl());
    }

    @Test
    void errorDeNegocioConservaSuEstadoYMensaje() {
        var exception = new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Registro no encontrado"
        );

        var response = handler.manejar(exception);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(
                "Registro no encontrado",
                response.getBody().get("mensaje")
        );
        assertNotNull(response.getHeaders().getCacheControl());
    }

    @Test
    void errorSinMensajeUsaTextoGenerico() {
        var exception = new ResponseStatusException(HttpStatus.BAD_REQUEST);

        var response = handler.manejar(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "No se pudo completar la solicitud",
                response.getBody().get("mensaje")
        );
    }
}
