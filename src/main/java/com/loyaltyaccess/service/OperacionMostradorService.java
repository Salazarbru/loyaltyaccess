package com.loyaltyaccess.service;

import com.loyaltyaccess.dto.*;
import com.loyaltyaccess.entity.*;
import com.loyaltyaccess.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.*;
import java.util.*;

@Service
public class OperacionMostradorService {
    private final TarjetaClienteRepository tarjetas;
    private final BusquedaClienteService busqueda;
    private final MovimientoLealtadRepository movimientos;
    private final PremioLealtadRepository premios;
    private final TarjetaDigitalService tarjetaDigital;
    private final com.loyaltyaccess.negocio.NegocioRepository negocios;
    public OperacionMostradorService(TarjetaClienteRepository tarjetas, BusquedaClienteService busqueda,
            MovimientoLealtadRepository movimientos, PremioLealtadRepository premios, TarjetaDigitalService tarjetaDigital,
            com.loyaltyaccess.negocio.NegocioRepository negocios) {
        this.tarjetas = tarjetas; this.busqueda = busqueda; this.movimientos = movimientos;
        this.premios = premios; this.tarjetaDigital = tarjetaDigital; this.negocios = negocios;
    }
    @Transactional(readOnly = true)
    public List<PremioResumenResponse> listarPremios(Long negocioId, String consulta) {
        var cliente = busqueda.encontrar(negocioId, consulta);
        return tarjetaDigital.premiosPara(negocioId, cliente).stream().filter(PremioResumenResponse::disponible).toList();
    }
    @Transactional
    public OperacionResponse registrarCompra(Long negocioId, CompraRequest request, String clave) {
        validarClave(clave);
        if (request == null || request.monto() == null || request.monto().scale() > 2 ||
            request.monto().compareTo(BigDecimal.ZERO) <= 0 ||
            request.monto().compareTo(new BigDecimal("99999999")) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa un monto positivo y válido");
        }
        ProgramaLealtad programa = tarjetaDigital.programa(negocioId);
        verificarActivo(programa);
        TarjetaCliente tarjeta = bloquear(negocioId, request.consulta());
        var anterior = movimientos.findByNegocioIdAndClaveIdempotencia(negocioId, clave);
        if (anterior.isPresent()) {
            MovimientoLealtad m = anterior.get();
            if (!m.getTarjetaId().equals(tarjeta.getId()) || !"COMPRA".equals(m.getTipo()) ||
                m.getMonto().compareTo(request.monto()) != 0) throw conflictoClave();
            return new OperacionResponse("Compra registrada anteriormente", m.getSaldoResultante(),
                    m.getUnidades(), programa.getTipo().name());
        }
        verificarIntervalo(negocioId, tarjeta, programa);
        long ganados;
        if (programa.getTipo() == com.loyaltyaccess.entity.TipoAcumulacion.SELLOS) ganados = 1;
        else {
            if (programa.getMontoPorPunto() == null || programa.getMontoPorPunto().compareTo(BigDecimal.ZERO) <= 0)
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Regla de puntos inválida");
            ganados = request.monto().divide(programa.getMontoPorPunto(), 0, RoundingMode.DOWN).longValueExact();
        }
        long saldo = Math.addExact(tarjeta.getSaldo(), ganados);
        tarjeta.setSaldo(saldo);
        MovimientoLealtad mov = movimiento(negocioId, tarjeta.getId(), clave, "COMPRA", ganados, saldo);
        mov.setMonto(request.monto());
        movimientos.save(mov);
        return new OperacionResponse("Compra registrada", saldo, ganados, programa.getTipo().name());
    }
    @Transactional
    public OperacionResponse canjear(Long negocioId, CanjeRequest request, String clave) {
        validarClave(clave);
        if (request == null || request.premioId() == null || request.premioId() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona un premio válido");
        }
        ProgramaLealtad programa = tarjetaDigital.programa(negocioId);
        verificarActivo(programa);
        TarjetaCliente tarjeta = bloquear(negocioId, request.consulta());
        var anterior = movimientos.findByNegocioIdAndClaveIdempotencia(negocioId, clave);
        if (anterior.isPresent()) {
            MovimientoLealtad m = anterior.get();
            if (!m.getTarjetaId().equals(tarjeta.getId()) || !"CANJE".equals(m.getTipo()) ||
                !Objects.equals(m.getPremioId(), request.premioId())) throw conflictoClave();
            return new OperacionResponse("Canje registrado anteriormente", m.getSaldoResultante(),
                    0L, programa.getTipo().name());
        }
        PremioLealtad premio = premios.findByIdAndNegocioIdAndActivoTrue(request.premioId(), negocioId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Premio no disponible"));
        if (premio.getCosto() == null || premio.getCosto() <= 0)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Premio mal configurado");
        if (!tarjetaDigital.cumpleNivel(tarjeta.getNivel(), premio.getNivelMinimo()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El nivel del cliente no permite este premio");
        if (tarjeta.getSaldo() < premio.getCosto())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Saldo insuficiente para el canje");
        long saldo = tarjeta.getSaldo() - premio.getCosto();
        tarjeta.setSaldo(saldo);
        MovimientoLealtad mov = movimiento(negocioId, tarjeta.getId(), clave, "CANJE", -premio.getCosto(), saldo);
        mov.setPremioId(premio.getId());
        movimientos.save(mov);
        return new OperacionResponse("Premio canjeado", saldo, 0L, programa.getTipo().name());
    }
    private TarjetaCliente bloquear(Long negocioId, String consulta) {
        // Primero resolver dentro del negocio; después bloquear por ID para serializar compras/canjes concurrentes.
        TarjetaCliente encontrada = busqueda.encontrar(negocioId, consulta);
        return tarjetas.bloquear(negocioId, encontrada.getId()).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado en este negocio"));
    }
    private MovimientoLealtad movimiento(Long negocioId, Long tarjetaId, String clave, String tipo,
                                         long unidades, long saldo) {
        var m = new MovimientoLealtad();
        m.setNegocioId(negocioId); m.setTarjetaId(tarjetaId); m.setClaveIdempotencia(clave);
        m.setTipo(tipo); m.setUnidades(unidades); m.setSaldoResultante(saldo);
        return m;
    }
    private void validarClave(String clave) {
        if (clave == null || !clave.matches("[A-Za-z0-9_-]{16,80}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta clave de idempotencia válida");
        }
    }
    /** Antifraude (RF18): no se acepta otra compra de la misma tarjeta dentro del intervalo configurado, en horas. */
    private void verificarIntervalo(Long negocioId, TarjetaCliente tarjeta, ProgramaLealtad programa) {
        int horas = programa.getIntervaloMinVisitas();
        if (horas <= 0) return;
        movimientos.findFirstByNegocioIdAndTarjetaIdAndTipoOrderByFechaDesc(negocioId, tarjeta.getId(), "COMPRA")
            .filter(m -> m.getFecha().plus(java.time.Duration.ofHours(horas)).isAfter(java.time.Instant.now()))
            .ifPresent(m -> {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya hay una compra registrada hace menos de " + horas + " hora(s)");
            });
    }

    private void verificarActivo(ProgramaLealtad programa) {
        if (negocios.findById(programa.getNegocioId()).map(n -> n.getEstado() != com.loyaltyaccess.negocio.EstadoNegocio.ACTIVO).orElse(false)) throw new ResponseStatusException(HttpStatus.LOCKED,
            "El negocio no está activo: pendiente de aprobación o suspendido");
    }
    private ResponseStatusException conflictoClave() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Clave de idempotencia usada en otra operación");
    }
}
