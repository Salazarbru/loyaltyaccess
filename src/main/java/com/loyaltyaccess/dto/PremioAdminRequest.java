package com.loyaltyaccess.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PremioAdminRequest(
        String tipo,
        String nombre,
        Long costoPuntos,
        Integer existencias,
        LocalDate vigenciaHasta,
        String nivelMinimo,
        String producto,
        BigDecimal porcentaje,
        BigDecimal monto
) {}
