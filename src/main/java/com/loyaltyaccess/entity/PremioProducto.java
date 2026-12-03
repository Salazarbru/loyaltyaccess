package com.loyaltyaccess.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;

@Entity
@DiscriminatorValue("PRODUCTO")
public class PremioProducto extends Premio {

    @Column(name = "producto", length = 150)
    private String producto;

    protected PremioProducto() {
    }

    public PremioProducto(Long negocioId, String nombre, Long costoPuntos,
                          Integer existencias, LocalDate vigenciaHasta,
                          String nivelMinimo, String producto) {
        super(negocioId, nombre, costoPuntos, existencias, vigenciaHasta, nivelMinimo);
        this.producto = producto;
    }

    @Override
    public Beneficio aplicar() {
        return new Beneficio("PRODUCTO", producto, null);
    }

    public String getProducto() { return producto; }
    public void setProducto(String producto) { this.producto = producto; }
}
