package com.loyaltyaccess.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PremioAdminResponse(
        Long id,
        String tipo,
        String nombre,
        Long costoPuntos,
        Integer existencias,
        LocalDate vigenciaHasta,
        String nivelMinimo,
        boolean activo,
        boolean disponible,
        String producto,
        BigDecimal porcentaje,
        BigDecimal monto
) {}
