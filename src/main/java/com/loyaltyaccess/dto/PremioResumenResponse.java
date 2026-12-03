package com.loyaltyaccess.dto;
public record PremioResumenResponse(Long id, String nombre, Long costo, String nivelMinimo,
                                    boolean disponible, long faltantes) {}
