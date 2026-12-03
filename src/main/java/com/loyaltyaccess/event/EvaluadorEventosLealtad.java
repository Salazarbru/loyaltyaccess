package com.loyaltyaccess.event;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class EvaluadorEventosLealtad {

    public record ResumenPremio(String nombrePremio, int costoPuntos) {}

    private final GestorEventos gestorEventos;

    public EvaluadorEventosLealtad(GestorEventos gestorEventos) {
        this.gestorEventos = Objects.requireNonNull(gestorEventos);
    }

    public void evaluarTrasAcumulacion(
            boolean operacionAnulada,
            int puntosGanados,
            int saldoActual,
            Long clienteId,
            String nombreCliente,
            Long negocioId,
            String nombreNegocio,
            List<ResumenPremio> premiosDelNegocio
    ) {
        if (operacionAnulada) {
            return;
        }

        Objects.requireNonNull(clienteId, "El ID del cliente es obligatorio");
        Objects.requireNonNull(negocioId, "El ID del negocio es obligatorio");
        Objects.requireNonNull(nombreNegocio, "El nombre del negocio es obligatorio");

        if (puntosGanados <= 0) {
            return;
        }

        gestorEventos.notificar(new EventoLealtad(
                TipoEventoLealtad.PUNTOS_ABONADOS,
                String.format("Acumulaste %d puntos en %s. Saldo actual: %d.", puntosGanados, nombreNegocio, saldoActual),
                clienteId,
                nombreCliente,
                negocioId,
                nombreNegocio,
                puntosGanados,
                saldoActual
        ));

        if (premiosDelNegocio == null) {
            return;
        }

        for (ResumenPremio premio : premiosDelNegocio) {
            int costo = premio.costoPuntos();
            if (costo <= 0) {
                continue;
            }

            if (saldoActual >= costo) {
                gestorEventos.notificar(new EventoLealtad(
                        TipoEventoLealtad.PREMIO_DISPONIBLE,
                        String.format("Ya puedes canjear '%s' (%d pts) en %s.", premio.nombrePremio(), costo, nombreNegocio),
                        clienteId,
                        nombreCliente,
                        negocioId,
                        nombreNegocio,
                        puntosGanados,
                        saldoActual
                ));
            } else {
                int faltantes = costo - saldoActual;
                // faltantes / costo < 0.10  <=>  faltantes * 10 < costo (en enteros positivos)
                if (faltantes * 10 < costo) {
                    gestorEventos.notificar(new EventoLealtad(
                            TipoEventoLealtad.PREMIO_CERCANO,
                            String.format("Te faltan %d puntos para '%s' en %s.", faltantes, premio.nombrePremio(), nombreNegocio),
                            clienteId,
                            nombreCliente,
                            negocioId,
                            nombreNegocio,
                            puntosGanados,
                            saldoActual
                    ));
                }
            }
        }
    }
}