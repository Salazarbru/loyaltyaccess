package com.loyaltyaccess.controller;

import com.loyaltyaccess.dto.PremioAdminRequest;
import com.loyaltyaccess.dto.PremioAdminResponse;
import com.loyaltyaccess.dto.PremioEstadoRequest;
import com.loyaltyaccess.service.OperadorAccessService;
import com.loyaltyaccess.service.PremioAdminService;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/negocios/{negocioId}/premios/catalogo")
public class PremioAdminController {

    private final PremioAdminService servicio;
    private final OperadorAccessService acceso;

    public PremioAdminController(
            PremioAdminService servicio,
            OperadorAccessService acceso) {
        this.servicio = servicio;
        this.acceso = acceso;
    }

    @GetMapping
    public ResponseEntity<List<PremioAdminResponse>> listar(
            @PathVariable Long negocioId,
            @RequestHeader(value = "X-Operador-Token", required = false) String token) {

        acceso.verificarDueno(negocioId, token);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(servicio.listar(negocioId));
    }

    @PostMapping
    public ResponseEntity<PremioAdminResponse> crear(
            @PathVariable Long negocioId,
            @RequestHeader(value = "X-Operador-Token", required = false) String token,
            @RequestBody PremioAdminRequest request) {

        acceso.verificarDueno(negocioId, token);

        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(servicio.crear(negocioId, request));
    }

    @PutMapping("/{premioId}")
    public ResponseEntity<PremioAdminResponse> actualizar(
            @PathVariable Long negocioId,
            @PathVariable Long premioId,
            @RequestHeader(value = "X-Operador-Token", required = false) String token,
            @RequestBody PremioAdminRequest request) {

        acceso.verificarDueno(negocioId, token);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(servicio.actualizar(negocioId, premioId, request));
    }

    @PatchMapping("/{premioId}/estado")
    public ResponseEntity<PremioAdminResponse> cambiarEstado(
            @PathVariable Long negocioId,
            @PathVariable Long premioId,
            @RequestHeader(value = "X-Operador-Token", required = false) String token,
            @RequestBody PremioEstadoRequest request) {

        acceso.verificarDueno(negocioId, token);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(servicio.cambiarEstado(
                        negocioId,
                        premioId,
                        request.activo()
                ));
    }
}
