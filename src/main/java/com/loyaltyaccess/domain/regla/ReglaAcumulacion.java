package com.loyaltyaccess.domain.regla;

import com.loyaltyaccess.domain.Compra;
import com.loyaltyaccess.domain.TarjetaLealtad;

/** Strategy para calcular puntos o sellos generados por una compra. */
public interface ReglaAcumulacion {
    int calcular(Compra compra, TarjetaLealtad tarjeta);
}
