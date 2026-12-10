package com.loyaltyaccess.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Empleado opcional de un negocio. Opera el mostrador con su PIN (guardado como hash).
 */
@Entity
@DiscriminatorValue("CAJERO")
@Getter
@Setter
@NoArgsConstructor
public class Cajero extends Operador {

    @Column
    private String pinHash;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(name = "negocio_id")
    private Long negocioId;
}
