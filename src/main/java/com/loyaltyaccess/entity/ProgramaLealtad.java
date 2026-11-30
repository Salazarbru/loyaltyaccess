package com.loyaltyaccess.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

/** Puente de los issues de mostrador y tarjeta hasta que B07/B17 definan el programa oficial. */
@Entity
@Table(name = "programas_lealtad")
public class ProgramaLealtad {
    @Id @Column(name = "negocio_id") private Long negocioId;
    @Column(nullable = false) private String nombreNegocio;
    @Column(nullable = false) private String nombrePrograma;
    @Column(nullable = false, length = 12) private String tipo = "PUNTOS";
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal pesosPorPunto = BigDecimal.TEN;
    @Column(nullable = false) private boolean suspendido;
    public Long getNegocioId() { return negocioId; }
    public void setNegocioId(Long x) { negocioId = x; }
    public String getNombreNegocio() { return nombreNegocio; }
    public void setNombreNegocio(String x) { nombreNegocio = x; }
    public String getNombrePrograma() { return nombrePrograma; }
    public void setNombrePrograma(String x) { nombrePrograma = x; }
    public String getTipo() { return tipo; }
    public void setTipo(String x) { tipo = x; }
    public BigDecimal getPesosPorPunto() { return pesosPorPunto; }
    public void setPesosPorPunto(BigDecimal x) { pesosPorPunto = x; }
    public boolean isSuspendido() { return suspendido; }
    public void setSuspendido(boolean x) { suspendido = x; }
}
