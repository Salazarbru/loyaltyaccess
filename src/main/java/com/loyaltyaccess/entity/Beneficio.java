package com.loyaltyaccess.entity;

import java.math.BigDecimal;

public record Beneficio(
        String tipo,
        String descripcion,
        BigDecimal valor
) {}
