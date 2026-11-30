package com.loyaltyaccess.event;

import java.time.Instant;
import java.util.Objects;

public class EventoLealtad {

    private final TipoEventoLealtad tipo;
    private final String detalle;
    private final Long clienteId;
    private final String nombreCliente;
    private final Long negocioId;
    private final String nombreNegocio;
    private final int puntosOperacion;
    private final int saldoResultante;
    private final Instant ocurridoEn;

    public EventoLealtad(
            TipoEventoLealtad tipo,
            String detalle,
            Long clienteId,
            String nombreCliente,
            Long negocioId,
            String nombreNegocio,
            int puntosOperacion,
            int saldoResultante
    ) {
        this.tipo = Objects.requireNonNull(tipo, "El tipo de evento es obligatorio");
        this.detalle = Objects.requireNonNull(detalle, "El detalle del evento es obligatorio");
        this.clienteId = Objects.requireNonNull(clienteId, "El ID del cliente es obligatorio");
        this.nombreCliente = nombreCliente != null && !nombreCliente.isBlank() ? nombreCliente : "Cliente";
        this.negocioId = Objects.requireNonNull(negocioId, "El ID del negocio es obligatorio");
        this.nombreNegocio = Objects.requireNonNull(nombreNegocio, "El nombre del negocio es obligatorio");
        this.puntosOperacion = puntosOperacion;
        this.saldoResultante = saldoResultante;
        this.ocurridoEn = Instant.now();
    }

    public TipoEventoLealtad getTipo() {
        return tipo;
    }

    public String getDetalle() {
        return detalle;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public Long getNegocioId() {
        return negocioId;
    }

    public String getNombreNegocio() {
        return nombreNegocio;
    }

    public int getPuntosOperacion() {
        return puntosOperacion;
    }

    public int getSaldoResultante() {
        return saldoResultante;
    }

    public Instant getOcurridoEn() {
        return ocurridoEn;
    }
}