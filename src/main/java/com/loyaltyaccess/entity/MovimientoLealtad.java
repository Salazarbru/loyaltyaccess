package com.loyaltyaccess.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "movimientos_lealtad", uniqueConstraints =
    @UniqueConstraint(name = "uk_movimiento_idempotencia", columnNames = {"negocio_id", "clave_idempotencia"}),
    indexes = @Index(name = "idx_mov_tarjeta", columnList = "tarjeta_id,fecha"))
public class MovimientoLealtad {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "negocio_id", nullable = false) private Long negocioId;
    @Column(name = "tarjeta_id", nullable = false) private Long tarjetaId;
    @Column(name = "clave_idempotencia", nullable = false, length = 80) private String claveIdempotencia;
    @Column(nullable = false, length = 10) private String tipo;
    @Column(precision = 12, scale = 2) private BigDecimal monto;
    private Long premioId;
    @Column(nullable = false) private Long unidades;
    @Column(nullable = false) private Long saldoResultante;
    @Column(nullable = false) private Instant fecha = Instant.now();
    public Long getId() { return id; }
    public Long getNegocioId() { return negocioId; }
    public void setNegocioId(Long x) { negocioId = x; }
    public Long getTarjetaId() { return tarjetaId; }
    public void setTarjetaId(Long x) { tarjetaId = x; }
    public String getClaveIdempotencia() { return claveIdempotencia; }
    public void setClaveIdempotencia(String x) { claveIdempotencia = x; }
    public String getTipo() { return tipo; }
    public void setTipo(String x) { tipo = x; }
    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal x) { monto = x; }
    public Long getPremioId() { return premioId; }
    public void setPremioId(Long x) { premioId = x; }
    public Long getUnidades() { return unidades; }
    public void setUnidades(Long x) { unidades = x; }
    public Long getSaldoResultante() { return saldoResultante; }
    public void setSaldoResultante(Long x) { saldoResultante = x; }
    public Instant getFecha() { return fecha; }
}
