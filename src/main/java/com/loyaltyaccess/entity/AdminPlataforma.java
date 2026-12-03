package com.loyaltyaccess.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

/**
 * Administrador de la plataforma: aprueba, suspende y reactiva negocios.
 * No es un operador de mostrador.
 */
@Entity
@DiscriminatorValue("ADMIN")
@NoArgsConstructor
public class AdminPlataforma extends Usuario {
}
