package com.loyaltyaccess.plantilla;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "plantillas")
@Getter
@Setter
@NoArgsConstructor
public class Plantilla {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String codigo;

    @NotBlank
    @Column(nullable = false)
    private String nombre;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoReglaPlantilla tipo;

    @NotBlank
    @Column(name = "parametros_json", nullable = false, length = 1000)
    private String parametrosJson;

    @Column(nullable = false)
    private boolean activa = true;

    public Plantilla(String codigo, String nombre, TipoReglaPlantilla tipo, String parametrosJson, boolean activa) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.tipo = tipo;
        this.parametrosJson = parametrosJson;
        this.activa = activa;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public TipoReglaPlantilla getTipo() {
        return tipo;
    }

    public void setTipo(TipoReglaPlantilla tipo) {
        this.tipo = tipo;
    }

    public String getParametrosJson() {
        return parametrosJson;
    }

    public void setParametrosJson(String parametrosJson) {
        this.parametrosJson = parametrosJson;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}
