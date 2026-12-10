package com.loyaltyaccess.entity;

import com.loyaltyaccess.domain.regla.ReglaAcumulacion;
import com.loyaltyaccess.domain.regla.ReglaPorMonto;
import com.loyaltyaccess.domain.regla.ReglaPorVisita;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "programas_lealtad", uniqueConstraints =
        @UniqueConstraint(name = "uk_programa_negocio", columnNames = "negocio_id"))
public class ProgramaLealtad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(name = "vigencia_meses", nullable = false)
    private int vigenciaMeses;

    @Column(name = "intervalo_min_visitas", nullable = false)
    private int intervaloMinVisitas;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoAcumulacion tipo;

    /* FK lógica temporal: se convertirá a @OneToOne Negocio al integrar el issue #76. */
    @Column(name = "negocio_id", nullable = false, unique = true)
    private Long negocioId;

    @Column(name = "monto_por_punto", precision = 12, scale = 2)
    private BigDecimal montoPorPunto;

    @Column(name = "tope_por_compra")
    private Integer topePorCompra;

    @Column(name = "sellos_por_visita")
    private Integer sellosPorVisita;

    @Column(name = "meta_sellos")
    private Integer metaSellos;

    protected ProgramaLealtad() { }

    public ProgramaLealtad(String nombre, int vigenciaMeses, int intervaloMinVisitas,
                           TipoAcumulacion tipo, Long negocioId,
                           BigDecimal montoPorPunto, Integer topePorCompra,
                           Integer sellosPorVisita, Integer metaSellos) {
        this.nombre = nombre;
        this.vigenciaMeses = vigenciaMeses;
        this.intervaloMinVisitas = intervaloMinVisitas;
        this.tipo = tipo;
        this.negocioId = negocioId;
        this.montoPorPunto = montoPorPunto;
        this.topePorCompra = topePorCompra;
        this.sellosPorVisita = sellosPorVisita;
        this.metaSellos = metaSellos;
        validarConfiguracion();
    }

    public void actualizar(String nombre, int vigenciaMeses, int intervaloMinVisitas,
                           TipoAcumulacion tipo, BigDecimal montoPorPunto,
                           Integer topePorCompra, Integer sellosPorVisita, Integer metaSellos) {
        this.nombre = nombre;
        this.vigenciaMeses = vigenciaMeses;
        this.intervaloMinVisitas = intervaloMinVisitas;
        this.tipo = tipo;
        this.montoPorPunto = montoPorPunto;
        this.topePorCompra = topePorCompra;
        this.sellosPorVisita = sellosPorVisita;
        this.metaSellos = metaSellos;
        validarConfiguracion();
    }

    public void validarConfiguracion() {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre es obligatorio");
        if (vigenciaMeses <= 0) throw new IllegalArgumentException("vigenciaMeses debe ser mayor que cero");
        if (intervaloMinVisitas <= 0) throw new IllegalArgumentException("intervaloMinVisitas debe ser mayor que cero");
        if (tipo == null) throw new IllegalArgumentException("El tipo de acumulación es obligatorio");
        if (negocioId == null || negocioId <= 0) throw new IllegalArgumentException("negocioId debe ser válido");
        if (tipo == TipoAcumulacion.PUNTOS) {
            new ReglaPorMonto(montoPorPunto, topePorCompra == null ? 0 : topePorCompra);
            sellosPorVisita = null;
            metaSellos = null;
        } else {
            new ReglaPorVisita(sellosPorVisita == null ? 0 : sellosPorVisita,
                    metaSellos == null ? 0 : metaSellos);
            montoPorPunto = null;
            topePorCompra = null;
        }
    }

    public ReglaAcumulacion getReglaAcumulacion() {
        validarConfiguracion();
        return tipo == TipoAcumulacion.PUNTOS
                ? new ReglaPorMonto(montoPorPunto, topePorCompra)
                : new ReglaPorVisita(sellosPorVisita, metaSellos);
    }

    public int calcular(com.loyaltyaccess.domain.Compra compra,
                        com.loyaltyaccess.domain.TarjetaLealtad tarjeta) {
        return getReglaAcumulacion().calcular(compra, tarjeta);
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public int getVigenciaMeses() { return vigenciaMeses; }
    public int getIntervaloMinVisitas() { return intervaloMinVisitas; }
    public TipoAcumulacion getTipo() { return tipo; }
    public Long getNegocioId() { return negocioId; }
    public BigDecimal getMontoPorPunto() { return montoPorPunto; }
    public Integer getTopePorCompra() { return topePorCompra; }
    public Integer getSellosPorVisita() { return sellosPorVisita; }
    public Integer getMetaSellos() { return metaSellos; }
}
