package com.loyaltyaccess.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import com.loyaltyaccess.negocio.NegocioNoEncontradoException;
import com.loyaltyaccess.negocio.NegocioSuspendidoException;

import java.util.Map;

@RestControllerAdvice
public class ApiErrorHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> manejar(
            ResponseStatusException ex) {

        String mensaje = ex.getReason() == null
                ? "No se pudo completar la solicitud"
                : ex.getReason();

        return ResponseEntity.status(ex.getStatusCode())
                .cacheControl(CacheControl.noStore())
                .body(Map.of("mensaje", mensaje));
    }

    @ExceptionHandler(NegocioNoEncontradoException.class)
    public ResponseEntity<Map<String, String>> manejarNegocioNoEncontrado(NegocioNoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .cacheControl(CacheControl.noStore())
                .body(Map.of("mensaje", "Negocio no encontrado"));
    }

    @ExceptionHandler(NegocioSuspendidoException.class)
    public ResponseEntity<Map<String, String>> manejarNegocioNoActivo(NegocioSuspendidoException ex) {
        return ResponseEntity.status(HttpStatus.LOCKED)
                .cacheControl(CacheControl.noStore())
                .body(Map.of("mensaje", "El negocio no está activo: pendiente de aprobación o suspendido"));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> manejarIntegridad(
            DataIntegrityViolationException ex) {

        String mensaje = "La operación entra en conflicto con un registro existente o con una restricción de datos";

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .cacheControl(CacheControl.noStore())
                .body(Map.of("mensaje", mensaje));
    }
}
