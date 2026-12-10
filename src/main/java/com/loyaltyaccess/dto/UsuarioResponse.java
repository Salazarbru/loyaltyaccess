package com.loyaltyaccess.dto;

/**
 * Datos que la API devuelve. No incluye la clave ni su hash (RNF2).
 */
public record UsuarioResponse(Long id, String nombre, String correo) {
}
