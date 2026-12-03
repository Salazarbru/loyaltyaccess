package com.loyaltyaccess.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class GestorEventos {

    private final ApplicationEventPublisher eventPublisher;
    private final List<ObservadorLealtad> observadores = new CopyOnWriteArrayList<>();

    public GestorEventos(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = Objects.requireNonNull(eventPublisher);
    }

    public void suscribir(ObservadorLealtad observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public void desuscribir(ObservadorLealtad observador) {
        observadores.remove(observador);
    }

    public List<ObservadorLealtad> getObservadores() {
        return Collections.unmodifiableList(observadores);
    }

    public void notificar(EventoLealtad evento) {
        Objects.requireNonNull(evento, "No se puede notificar un evento nulo");
        eventPublisher.publishEvent(evento);
    }

    public void despacharObservadores(EventoLealtad evento) {
        Objects.requireNonNull(evento, "No se puede despachar un evento nulo");
        for (ObservadorLealtad observador : observadores) {
            observador.actualizar(evento);
        }
    }
}