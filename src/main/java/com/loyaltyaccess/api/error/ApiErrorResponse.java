package com.loyaltyaccess.api.error;

import java.time.Instant;
import java.util.List;

/** Formato único de errores públicos. Nunca contiene stack traces ni SQL. */
public record ApiErrorResponse(
        int codigo,
        String mensaje,
        List<String> detalles,
        Instant timestamp) {

    public ApiErrorResponse(int codigo, String mensaje, List<String> detalles) {
        this(codigo, mensaje, detalles == null ? List.of() : List.copyOf(detalles), Instant.now());
    }
}
