package com.loyaltyaccess.dto;

import java.time.Instant;

/** Cliente sin actividad en el periodo indicado; ultimaActividad es null si nunca movió saldo (RF23). */
public record ClienteInactivo(Long tarjetaId, String nombre, Instant ultimaActividad) {
}
