package com.loyaltyaccess.dto;

/**
 * Resultado de revertir un canje: el canje original no se borra; se crea un movimiento de anulación.
 */
public record AnulacionCanjeResponse(Long movimientoOriginalId, Long anulacionId,
                                     long saldoResultante, long unidadesDevueltas) {
}
