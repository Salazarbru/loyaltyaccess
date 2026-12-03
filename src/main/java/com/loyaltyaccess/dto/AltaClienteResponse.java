package com.loyaltyaccess.dto;

/** Tarjeta creada para el cliente: código corto y QR, sin datos personales en el código (RNF5). */
public record AltaClienteResponse(Long tarjetaId, String nombre, String codigoCorto, String codigoQr) {
}
