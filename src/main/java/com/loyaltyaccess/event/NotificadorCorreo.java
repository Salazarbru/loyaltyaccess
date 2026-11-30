package com.loyaltyaccess.event;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class NotificadorCorreo implements ObservadorLealtad {

    private static final Logger log = LoggerFactory.getLogger(NotificadorCorreo.class);

    private final GestorEventos gestorEventos;
    private final List<String> avisosEnviados = Collections.synchronizedList(new ArrayList<>());

    public NotificadorCorreo(GestorEventos gestorEventos) {
        this.gestorEventos = gestorEventos;
    }

    @PostConstruct
    public void registrarEnGestor() {
        gestorEventos.suscribir(this);
    }

    @PreDestroy
    public void retirarDelGestor() {
        gestorEventos.desuscribir(this);
    }

    @Override
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void actualizar(EventoLealtad evento) {
        if (evento == null) {
            return;
        }

        String mensaje = construirAvisoDelNegocio(evento);
        avisosEnviados.add(mensaje);
        log.info("[NOTIFICACION_CORREO] {}", mensaje);
    }

    private String construirAvisoDelNegocio(EventoLealtad evento) {
        return String.format(
                "Negocio: %s (ID: %d) | Cliente ID: %d (%s) | Tipo: %s | Saldo: %d | Detalle: %s",
                evento.getNombreNegocio(),
                evento.getNegocioId(),
                evento.getClienteId(),
                evento.getNombreCliente(),
                evento.getTipo(),
                evento.getSaldoResultante(),
                evento.getDetalle()
        );
    }

    public List<String> getAvisosEnviados() {
        return List.copyOf(avisosEnviados);
    }

    public void limpiarAvisos() {
        avisosEnviados.clear();
    }
}