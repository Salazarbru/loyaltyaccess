package com.loyaltyaccess.dto;

/** Datos del cajero. Nunca incluye el PIN ni su hash (RNF6). */
public record CajeroResponse(Long id, String nombre, boolean activo) {
}
