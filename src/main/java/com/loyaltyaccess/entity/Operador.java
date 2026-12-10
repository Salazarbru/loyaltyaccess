package com.loyaltyaccess.entity;

import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

/**
 * Usuario que atiende en mostrador: puede registrar compras y canjear premios.
 * Es la base de Dueno (que trabaja solo) y de Cajero (empleado opcional).
 */
@Entity
@NoArgsConstructor
public abstract class Operador extends Usuario {
}
