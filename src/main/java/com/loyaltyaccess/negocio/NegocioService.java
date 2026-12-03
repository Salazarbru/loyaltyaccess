package com.loyaltyaccess.negocio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class NegocioService {

    public record RespuestaNegocio(
            Long id,
            String nombre,
            String giro,
            EstadoNegocio estado,
            boolean suspendido,
            String motivoSuspension,
            String avisoEstado
    ) {
        public static RespuestaNegocio desdeEntidad(Negocio n) {
            boolean estaSuspendido = n.isSuspendido();
            String aviso = estaSuspendido
                    ? "negocio suspendido: " + (n.getMotivoSuspension() != null ? n.getMotivoSuspension() : "actividad sospechosa")
                    : "Negocio " + n.getEstado().name().toLowerCase();
            return new RespuestaNegocio(
                    n.getId(),
                    n.getNombre(),
                    n.getGiro(),
                    n.getEstado(),
                    estaSuspendido,
                    n.getMotivoSuspension(),
                    aviso
            );
        }
    }

    private final NegocioRepository negocioRepository;

    public NegocioService(NegocioRepository negocioRepository) {
        this.negocioRepository = Objects.requireNonNull(negocioRepository);
    }

    public Negocio crear(String nombre, String giro) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del negocio es obligatorio");
        }
        Negocio negocio = new Negocio(nombre.trim(), giro, null, EstadoNegocio.PENDIENTE, null);
        return negocioRepository.save(negocio);
    }

    public List<RespuestaNegocio> listar() {
        return negocioRepository.findAll().stream()
                .map(RespuestaNegocio::desdeEntidad)
                .toList();
    }

    public RespuestaNegocio consultar(Long id) {
        Negocio negocio = obtenerEntidad(id);
        return RespuestaNegocio.desdeEntidad(negocio);
    }

    @Transactional
    public RespuestaNegocio suspenderNegocio(Long id, String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo de suspensión es obligatorio");
        }
        Negocio negocio = obtenerEntidad(id);
        negocio.suspender(motivo);
        return RespuestaNegocio.desdeEntidad(negocioRepository.save(negocio));
    }

    @Transactional
    public RespuestaNegocio reactivarNegocio(Long id) {
        Negocio negocio = obtenerEntidad(id);
        negocio.activar();
        return RespuestaNegocio.desdeEntidad(negocioRepository.save(negocio));
    }

    /**
     * Validación única para operaciones de compra y canje (B17 y B19).
     */
    public void validarOperacionActiva(Long negocioId) {
        Negocio negocio = obtenerEntidad(negocioId);
        if (negocio.getEstado() != EstadoNegocio.ACTIVO) {
            throw new NegocioSuspendidoException("negocio suspendido");
        }
    }

    /** Aprueba un negocio pendiente (RF24). Solo el administrador lo invoca. */
    public RespuestaNegocio aprobar(Long id) {
        Negocio negocio = obtenerEntidad(id);
        if (negocio.getEstado() != EstadoNegocio.PENDIENTE) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT, "Solo se aprueban negocios pendientes");
        }
        negocio.activar();
        return RespuestaNegocio.desdeEntidad(negocioRepository.save(negocio));
    }

    public Negocio obtenerEntidad(Long id) {
        return negocioRepository.findById(id)
                .orElseThrow(() -> new NegocioNoEncontradoException("Negocio no encontrado con id: " + id));
    }
}