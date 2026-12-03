package com.loyaltyaccess.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "premios")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_premio", discriminatorType = DiscriminatorType.STRING)
public abstract class Premio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "negocio_id", nullable = false)
    private Long negocioId;

    @Column(nullable = false)
    private String nombre;

    @Column(name = "costo_puntos", nullable = false)
    private Long costoPuntos;

    @Column(nullable = false)
    private Integer existencias;

    @Column(name = "vigencia_hasta")
    private LocalDate vigenciaHasta;

    @Column(name = "nivel_minimo", length = 40)
    private String nivelMinimo;

    @Column(nullable = false)
    private boolean activo = true;

    protected Premio() {
    }

    protected Premio(Long negocioId, String nombre, Long costoPuntos,
                     Integer existencias, LocalDate vigenciaHasta,
                     String nivelMinimo) {
        this.negocioId = negocioId;
        this.nombre = nombre;
        this.costoPuntos = costoPuntos;
        this.existencias = existencias;
        this.vigenciaHasta = vigenciaHasta;
        this.nivelMinimo = nivelMinimo;
    }

    public boolean estaDisponible() {
        return estaDisponible(LocalDate.now());
    }

    public boolean estaDisponible(LocalDate fecha) {
        return activo
                && costoPuntos != null && costoPuntos > 0
                && existencias != null && existencias > 0
                && (vigenciaHasta == null || !fecha.isAfter(vigenciaHasta));
    }

    public abstract Beneficio aplicar();

    public void reducirExistencias() {
        if (existencias == null || existencias <= 0) {
            throw new IllegalStateException("El premio no tiene existencias disponibles");
        }
        existencias--;
    }

    public Long getId() { return id; }
    public Long getNegocioId() { return negocioId; }
    public void setNegocioId(Long negocioId) { this.negocioId = negocioId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Long getCostoPuntos() { return costoPuntos; }
    public void setCostoPuntos(Long costoPuntos) { this.costoPuntos = costoPuntos; }
    public Integer getExistencias() { return existencias; }
    public void setExistencias(Integer existencias) { this.existencias = existencias; }
    public LocalDate getVigenciaHasta() { return vigenciaHasta; }
    public void setVigenciaHasta(LocalDate vigenciaHasta) { this.vigenciaHasta = vigenciaHasta; }
    public String getNivelMinimo() { return nivelMinimo; }
    public void setNivelMinimo(String nivelMinimo) { this.nivelMinimo = nivelMinimo; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
