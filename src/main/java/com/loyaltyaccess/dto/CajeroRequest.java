package com.loyaltyaccess.dto;

/** Alta de cajero: nombre y PIN de 4 a 6 dígitos (RF19). */
public record CajeroRequest(String nombre, String pin) {
}
