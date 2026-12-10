package com.loyaltyaccess.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@DiscriminatorValue("LEALTAD")
public class MovimientoLealtad extends Movimiento {

    @Column(name = "negocio_id", nullable = false)
    private Long negocioId;

    @Column(name = "tarjeta_id", nullable = false)
    private Long tarjetaId;

    @Column(name = "clave_idempotencia", nullable = false, length = 80)
    private String claveIdempotencia;

    @Column(nullable = false, length = 10)
    private String tipo;

    @Column(precision = 12, scale = 2)
    private BigDecimal monto;

    // Referencia histórica al catálogo PremioLealtad.
    private Long premioId;

    @Column(name = "saldo_resultante", nullable = false)
    private Long saldoResultante;

    // Solo en ANULACION: canje original que se revierte y motivo registrado.
    @Column(name = "movimiento_original_id")
    private Long movimientoOriginalId;

    @Column(length = 200)
    private String motivo;

    public Long getMovimientoOriginalId() { return movimientoOriginalId; }
    public void setMovimientoOriginalId(Long movimientoOriginalId) { this.movimientoOriginalId = movimientoOriginalId; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public Long getNegocioId() {
        return negocioId;
    }

    public void setNegocioId(Long negocioId) {
        this.negocioId = negocioId;
    }

    public Long getTarjetaId() {
        return tarjetaId;
    }

    public void setTarjetaId(Long tarjetaId) {
        this.tarjetaId = tarjetaId;
    }

    public String getClaveIdempotencia() {
        return claveIdempotencia;
    }

    public void setClaveIdempotencia(String claveIdempotencia) {
        this.claveIdempotencia = claveIdempotencia;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public Long getPremioId() {
        return premioId;
    }

    public void setPremioId(Long premioId) {
        this.premioId = premioId;
    }

    public Long getSaldoResultante() {
        return saldoResultante;
    }

    public void setSaldoResultante(Long saldoResultante) {
        this.saldoResultante = saldoResultante;
    }
}
