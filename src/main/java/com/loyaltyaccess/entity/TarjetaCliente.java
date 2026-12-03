package com.loyaltyaccess.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tarjetas_cliente", indexes = {
    @Index(name = "idx_tarjeta_negocio_telefono", columnList = "negocio_id,telefono"),
    @Index(name = "idx_tarjeta_negocio_corto", columnList = "negocio_id,codigo_corto")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_tarjeta_negocio_qr", columnNames = {"negocio_id", "codigo_qr"}),
    @UniqueConstraint(name = "uk_tarjeta_codigo_corto_global", columnNames = {"codigo_corto"})
})
public class TarjetaCliente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "negocio_id", nullable = false)
    private Long negocioId;

    @Column(nullable = false)
    private String nombre;

    // Almacenar como dígitos, incluido código de país cuando corresponda.
    @Column(length = 20)
    private String telefono;

    // El QR contiene un token aleatorio, no información personal.
    @Column(name = "codigo_qr", nullable = false, length = 120)
    private String codigoQr;

    // Unico globalmente: /tarjeta/{codigoCorto} no lleva el id del negocio.
    @Column(name = "codigo_corto", nullable = false, length = 20)
    private String codigoCorto;

    @Column(nullable = false)
    private Long saldo = 0L;

    @Column(nullable = false, length = 40)
    private String nivel = "Inicial";

    public Long getId() { return id; }
    public Long getNegocioId() { return negocioId; }
    public void setNegocioId(Long negocioId) { this.negocioId = negocioId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getCodigoQr() { return codigoQr; }
    public void setCodigoQr(String codigoQr) { this.codigoQr = codigoQr; }
    public String getCodigoCorto() { return codigoCorto; }
    public void setCodigoCorto(String codigoCorto) { this.codigoCorto = codigoCorto; }
    public Long getSaldo() { return saldo; }
    public void setSaldo(Long saldo) { this.saldo = saldo; }
    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }
}
