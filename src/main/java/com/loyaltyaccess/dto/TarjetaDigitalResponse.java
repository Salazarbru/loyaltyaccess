package com.loyaltyaccess.dto;
import java.util.List;
public record TarjetaDigitalResponse(String nombreNegocio, String nombrePrograma, String codigoQr,
      long saldo, String nivel, String unidad, List<PremioResumenResponse> premios,
      PremioResumenResponse siguientePremio) {}
