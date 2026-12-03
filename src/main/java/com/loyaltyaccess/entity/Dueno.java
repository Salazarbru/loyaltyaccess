package com.loyaltyaccess.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

/**
 * Dueño del negocio. Puede operar el mostrador directamente, sin cajeros.
 */
@Entity
@DiscriminatorValue("DUENO")
@NoArgsConstructor
public class Dueno extends Operador {
}
