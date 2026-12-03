
package com.loyaltyaccess.negocio;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/negocios")
public class NegocioController {

    public record SolicitudCrearNegocio(String nombre, String giro) {}

    public record SolicitudSuspension(String motivo) {}

    private final NegocioService negocioService;

    public NegocioController(NegocioService negocioService) {
        this.negocioService = negocioService;
    }

    private void exigirAdmin(String rolHeader) {
        if (rolHeader == null ||
                !"ADMIN_PLATAFORMA".equalsIgnoreCase(rolHeader.trim())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo el administrador de la plataforma puede suspender o reactivar negocios"
            );
        }
    }

    private void exigirRolOperativo(String rolHeader) {
        if (rolHeader == null || rolHeader.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Rol requerido para consultar el negocio"
            );
        }

        String rol = rolHeader.trim().toUpperCase();

        if (!"ADMIN_PLATAFORMA".equals(rol)
                && !"DUENO".equals(rol)
                && !"CAJERO".equals(rol)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Rol sin permisos sobre el negocio"
            );
        }
    }

    @PatchMapping("/{id}/aprobar")
    public NegocioService.RespuestaNegocio aprobar(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Role", required = false) String rol
    ) {
        if (rol == null || !"ADMIN_PLATAFORMA".equals(rol.trim().toUpperCase())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo el administrador de la plataforma puede aprobar negocios");
        }
        return negocioService.aprobar(id);
    }

    @PostMapping
    public ResponseEntity<NegocioService.RespuestaNegocio> crear(
            @RequestBody SolicitudCrearNegocio solicitud,
            @RequestHeader(value = "X-User-Role", required = false) String rol
    ) {
        exigirRolOperativo(rol);

        if (solicitud == null) {
            throw new IllegalArgumentException("La solicitud es obligatoria");
        }

        Negocio creado = negocioService.crear(
                solicitud.nombre(),
                solicitud.giro()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(NegocioService.RespuestaNegocio.desdeEntidad(creado));
    }

    @GetMapping
    public List<NegocioService.RespuestaNegocio> listar(
            @RequestHeader(value = "X-User-Role", required = false) String rol
    ) {
        exigirRolOperativo(rol);
        return negocioService.listar();
    }

    @GetMapping("/{id}")
    public NegocioService.RespuestaNegocio consultar(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Role", required = false) String rol
    ) {
        exigirRolOperativo(rol);
        return negocioService.consultar(id);
    }

    @PatchMapping("/{id}/suspender")
    public NegocioService.RespuestaNegocio suspenderNegocio(
            @PathVariable Long id,
            @RequestBody(required = false) SolicitudSuspension solicitud,
            @RequestHeader(value = "X-User-Role", required = false) String rol
    ) {
        exigirAdmin(rol);

        String motivo = solicitud != null ? solicitud.motivo() : null;

        return negocioService.suspenderNegocio(id, motivo);
    }

    @PatchMapping("/{id}/reactivar")
    public NegocioService.RespuestaNegocio reactivarNegocio(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Role", required = false) String rol
    ) {
        exigirAdmin(rol);
        return negocioService.reactivarNegocio(id);
    }

    // Manejo de solicitudes inválidas: HTTP 400
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarSolicitudInvalida(
            IllegalArgumentException ex
    ) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }

    // Manejo de negocios suspendidos: HTTP 409
    @ExceptionHandler(NegocioSuspendidoException.class)
    public ResponseEntity<Map<String, String>> manejarNegocioSuspendido(
            NegocioSuspendidoException ex
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", ex.getMessage()));
    }

    // Manejo de negocios inexistentes: HTTP 404
    @ExceptionHandler(NegocioNoEncontradoException.class)
    public ResponseEntity<Map<String, String>> manejarNoEncontrado(
            NegocioNoEncontradoException ex
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }
}
