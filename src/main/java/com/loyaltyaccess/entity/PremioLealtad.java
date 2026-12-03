package com.loyaltyaccess.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "premios_lealtad", indexes = @Index(name = "idx_premios_negocio", columnList = "negocio_id,activo"))
public class PremioLealtad {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "negocio_id", nullable = false) private Long negocioId;
    @Column(nullable = false) private String nombre;
    @Column(nullable = false) private Long costo;
    @Column(name = "nivel_minimo", length = 40) private String nivelMinimo;
    @Column(nullable = false) private boolean activo = true;
    public Long getId() { return id; }
    public void setId(Long x) { id = x; }
    public Long getNegocioId() { return negocioId; }
    public void setNegocioId(Long x) { negocioId = x; }
    public String getNombre() { return nombre; }
    public void setNombre(String x) { nombre = x; }
    public Long getCosto() { return costo; }
    public void setCosto(Long x) { costo = x; }
    public String getNivelMinimo() { return nivelMinimo; }
    public void setNivelMinimo(String x) { nivelMinimo = x; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean x) { activo = x; }
}
