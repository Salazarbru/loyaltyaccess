package com.loyaltyaccess.dto;

/** Cliente con más compras en el periodo (RF22). */
public record ClienteFrecuente(Long tarjetaId, String nombre, long compras) {
}
