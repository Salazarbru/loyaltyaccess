package com.loyaltyaccess.event;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventosLealtadTest {

    private GestorEventos gestorEventos;
    private NotificadorCorreo notificadorCorreo;
    private EvaluadorEventosLealtad evaluadorEventosLealtad;

    @BeforeEach
    void setUp() {
        // Publicador simple para pruebas unitarias que entrega los eventos al GestorEventos
        ApplicationEventPublisher publisher = event -> {
            if (event instanceof EventoLealtad eventoLealtad) {
                gestorEventos.despacharObservadores(eventoLealtad);
            }
        };

        gestorEventos = new GestorEventos(publisher);
        notificadorCorreo = new NotificadorCorreo(gestorEventos);
        notificadorCorreo.registrarEnGestor();
        evaluadorEventosLealtad = new EvaluadorEventosLealtad(gestorEventos);
    }

    @Test
    void publicaPuntosAbonadosYPremioCercanoDelMismoNegocio() {
        evaluadorEventosLealtad.evaluarTrasAcumulacion(
                false,
                25,
                95,
                10L,
                "Ana",
                1L,
                "Cafetería Central",
                List.of(new EvaluadorEventosLealtad.ResumenPremio("Café Gratis", 100))
        );

        List<String> avisos = notificadorCorreo.getAvisosEnviados();
        assertEquals(2, avisos.size());
        assertTrue(avisos.get(0).contains("PUNTOS_ABONADOS"));
        assertTrue(avisos.get(0).contains("Cafetería Central"));
        assertTrue(avisos.get(1).contains("PREMIO_CERCANO"));
        assertFalse(avisos.get(0).contains("Otro Negocio"));
    }

    @Test
    void publicaPremioDisponibleAlAlcanzarCosto() {
        evaluadorEventosLealtad.evaluarTrasAcumulacion(
                false,
                20,
                100,
                10L,
                "Ana",
                1L,
                "Cafetería Central",
                List.of(new EvaluadorEventosLealtad.ResumenPremio("Café Gratis", 100))
        );

        List<String> avisos = notificadorCorreo.getAvisosEnviados();
        assertEquals(2, avisos.size());
        assertTrue(avisos.get(1).contains("PREMIO_DISPONIBLE"));
    }

    @Test
    void noPublicaAvisoSiElMovimientoEstaAnulado() {
        evaluadorEventosLealtad.evaluarTrasAcumulacion(
                true,
                20,
                100,
                10L,
                "Ana",
                1L,
                "Cafetería Central",
                List.of(new EvaluadorEventosLealtad.ResumenPremio("Café Gratis", 100))
        );

        assertTrue(notificadorCorreo.getAvisosEnviados().isEmpty());
    }

    @Test
    void noPublicaAvisoSiNoHayPuntosGanados() {
        evaluadorEventosLealtad.evaluarTrasAcumulacion(
                false,
                0,
                50,
                10L,
                "Ana",
                1L,
                "Cafetería Central",
                List.of(new EvaluadorEventosLealtad.ResumenPremio("Café Gratis", 100))
        );

        assertTrue(notificadorCorreo.getAvisosEnviados().isEmpty());
    }
}