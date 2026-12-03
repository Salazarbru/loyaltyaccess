package com.loyaltyaccess.service;

import com.loyaltyaccess.dto.CanjeRequest;
import com.loyaltyaccess.dto.OperacionResponse;
import com.loyaltyaccess.entity.MovimientoCanje;
import com.loyaltyaccess.entity.MovimientoLealtad;
import com.loyaltyaccess.entity.Premio;
import com.loyaltyaccess.entity.ProgramaLealtad;
import com.loyaltyaccess.entity.TarjetaCliente;
import com.loyaltyaccess.repository.MovimientoLealtadRepository;
import com.loyaltyaccess.repository.PremioRepository;
import com.loyaltyaccess.repository.TarjetaClienteRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

@Service
public class CanjePremioService {

    private final TarjetaClienteRepository tarjetas;
    private final BusquedaClienteService busqueda;
    private final MovimientoLealtadRepository movimientos;
    private final PremioRepository premios;
    private final TarjetaDigitalService tarjetaDigital;
    private final com.loyaltyaccess.negocio.NegocioRepository negocios;

    public CanjePremioService(
            TarjetaClienteRepository tarjetas,
            BusquedaClienteService busqueda,
            MovimientoLealtadRepository movimientos,
            PremioRepository premios,
            TarjetaDigitalService tarjetaDigital,
            com.loyaltyaccess.negocio.NegocioRepository negocios) {
        this.negocios = negocios;
        this.tarjetas = tarjetas;
        this.busqueda = busqueda;
        this.movimientos = movimientos;
        this.premios = premios;
        this.tarjetaDigital = tarjetaDigital;
    }

    @Transactional
    public OperacionResponse canjear(
            Long negocioId,
            CanjeRequest request,
            String clave) {

        validarClave(clave);

        if (negocioId == null || negocioId < 1) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Negocio inválido");
        }

        if (request == null || request.premioId() == null
                || request.premioId() < 1) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Selecciona un premio válido");
        }

        ProgramaLealtad programa = tarjetaDigital.programa(negocioId);

        if (negocios.findById(programa.getNegocioId()).map(n -> n.getEstado() != com.loyaltyaccess.negocio.EstadoNegocio.ACTIVO).orElse(false)) {
            throw new ResponseStatusException(
                HttpStatus.LOCKED,
                "El negocio está suspendido. No se permiten operaciones");
        }

        // Resolver la tarjeta dentro del negocio y bloquearla.
        TarjetaCliente encontrada = busqueda.encontrar(
            negocioId, request.consulta());

        TarjetaCliente tarjeta = tarjetas.bloquear(
            negocioId, encontrada.getId()
        ).orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Cliente no encontrado en este negocio"));

        // La consulta se hace después del bloqueo para evitar
        // duplicar operaciones concurrentes sobre la misma tarjeta.
        var anterior = movimientos.findByNegocioIdAndClaveIdempotencia(
            negocioId, clave);

        if (anterior.isPresent()) {
            MovimientoLealtad movimiento = anterior.get();

            // Solo se considera repetición válida si es un canje
            // del nuevo catálogo y coincide tarjeta y premio.
            if (!(movimiento instanceof MovimientoCanje canjeAnterior)
                    || !Objects.equals(
                        movimiento.getTarjetaId(), tarjeta.getId())
                    || canjeAnterior.getPremio() == null
                    || !Objects.equals(
                        canjeAnterior.getPremio().getId(),
                        request.premioId())) {
                throw conflictoClave();
            }

            return new OperacionResponse(
                "Canje registrado anteriormente",
                movimiento.getSaldoResultante(),
                movimiento.getUnidades(),
                programa.getTipo().name()
            );
        }

        // Bloquear también el premio para impedir que dos tarjetas
        // consuman simultáneamente la última existencia.
        Premio premio = premios.bloquear(
            request.premioId(), negocioId
        ).orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "Premio no disponible"));

        if (!premio.estaDisponible()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El premio está inactivo, vencido o no tiene existencias");
        }

        if (!tarjetaDigital.cumpleNivel(
                tarjeta.getNivel(), premio.getNivelMinimo())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El nivel del cliente no permite este premio");
        }

        Long saldoActual = tarjeta.getSaldo();
        Long costo = premio.getCostoPuntos();

        if (saldoActual == null || saldoActual < costo) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Saldo insuficiente para el canje");
        }

        long saldoResultante = Math.subtractExact(saldoActual, costo);

        // Modificar ambas entidades dentro de la misma transacción.
        tarjeta.setSaldo(saldoResultante);
        premio.reducirExistencias();

        MovimientoCanje movimiento = new MovimientoCanje(premio);
        movimiento.setNegocioId(negocioId);
        movimiento.setTarjetaId(tarjeta.getId());
        movimiento.setClaveIdempotencia(clave);
        movimiento.setTipo("CANJE");
        movimiento.setUnidades(-costo);
        movimiento.setSaldoResultante(saldoResultante);

        // registradoPor permanece null hasta integrar una identidad
        // real del operador desde el sistema de autenticación.
        movimientos.save(movimiento);

        return new OperacionResponse(
            "Premio canjeado",
            saldoResultante,
            -costo,
            programa.getTipo().name()
        );
    }

    private void validarClave(String clave) {
        if (clave == null
                || !clave.matches("[A-Za-z0-9_-]{16,80}")) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Falta clave de idempotencia válida");
        }
    }

    private ResponseStatusException conflictoClave() {
        return new ResponseStatusException(
            HttpStatus.CONFLICT,
            "Clave de idempotencia usada en otra operación");
    }
}
