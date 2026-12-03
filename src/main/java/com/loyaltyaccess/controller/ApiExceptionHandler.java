package com.loyaltyaccess.controller;

import com.loyaltyaccess.api.error.ApiErrorResponse;
import com.loyaltyaccess.api.error.RecursoNoEncontradoException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> validacion(MethodArgumentNotValidException ex) {
        List<String> detalles = ex.getBindingResult().getFieldErrors().stream()
                .map(this::detalleCampo).toList();
        return respuesta(HttpStatus.BAD_REQUEST, "La solicitud contiene datos inválidos", detalles);
    }

    @ExceptionHandler({ConstraintViolationException.class, HttpMessageNotReadableException.class,
            IllegalArgumentException.class})
    public ResponseEntity<ApiErrorResponse> solicitudInvalida(Exception ex) {
        return respuesta(HttpStatus.BAD_REQUEST, "La solicitud contiene datos inválidos", List.of());
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ApiErrorResponse> noEncontrado(RecursoNoEncontradoException ex) {
        return respuesta(HttpStatus.NOT_FOUND, ex.getMessage(), List.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> conflicto(DataIntegrityViolationException ex) {
        // No exponer nombres de tablas, constraints ni mensajes del motor SQL.
        return respuesta(HttpStatus.CONFLICT,
                "La operación entra en conflicto con un registro existente", List.of());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiErrorResponse> estadoHttp(ResponseStatusException ex) {
        org.springframework.http.HttpStatusCode status = ex.getStatusCode();
        String mensaje = status.is4xxClientError()
                ? (ex.getReason() == null ? "No se pudo procesar la solicitud" : ex.getReason())
                : "Ocurrió un error al procesar la solicitud";

        return ResponseEntity.status(status)
                .body(new ApiErrorResponse(status.value(), mensaje, List.of()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> inesperado(Exception ex) {
        // No exponer detalles técnicos al cliente.
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiErrorResponse(
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        "Ocurrió un error interno. Intenta más tarde",
                        List.of()
                ));
    }

    private String detalleCampo(FieldError error) {
        return error.getField() + ": " + (error.getDefaultMessage() == null
                ? "valor inválido" : error.getDefaultMessage());
    }

    private ResponseEntity<ApiErrorResponse> respuesta(HttpStatus status, String mensaje,
                                                        List<String> detalles) {
        return ResponseEntity.status(status)
                .body(new ApiErrorResponse(status.value(), mensaje, detalles));
    }
}


