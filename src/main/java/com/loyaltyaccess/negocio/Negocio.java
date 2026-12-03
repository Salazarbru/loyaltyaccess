package com.loyaltyaccess.negocio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "negocios")
@Getter
@Setter
@NoArgsConstructor
public class Negocio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String giro = "General";

    private String logo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoNegocio estado = EstadoNegocio.ACTIVO;

    @Column(name = "motivo_suspension", length = 500)
    private String motivoSuspension;

    private String apiKey;

    public Negocio(String nombre, String giro, String logo, EstadoNegocio estado, String apiKey) {
        this.nombre = nombre;
        this.giro = giro != null && !giro.isBlank() ? giro : "General";
        this.logo = logo;
        this.estado = estado != null ? estado : EstadoNegocio.ACTIVO;
        this.apiKey = apiKey;
    }

    public void activar() {
        this.estado = EstadoNegocio.ACTIVO;
        this.motivoSuspension = null;
    }

    public void suspender(String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo de suspensión es obligatorio");
        }
        this.estado = EstadoNegocio.SUSPENDIDO;
        this.motivoSuspension = motivo.trim();
    }

    public boolean isSuspendido() {
        return this.estado == EstadoNegocio.SUSPENDIDO;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getGiro() {
        return giro;
    }

    public void setGiro(String giro) {
        this.giro = giro;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public EstadoNegocio getEstado() {
        return estado;
    }

    public void setEstado(EstadoNegocio estado) {
        this.estado = estado;
    }

    public String getMotivoSuspension() {
        return motivoSuspension;
    }

    public void setMotivoSuspension(String motivoSuspension) {
        this.motivoSuspension = motivoSuspension;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }
}