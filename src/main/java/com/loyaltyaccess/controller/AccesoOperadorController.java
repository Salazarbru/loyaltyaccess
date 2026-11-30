package com.loyaltyaccess.controller;

import com.loyaltyaccess.dto.*;
import com.loyaltyaccess.service.AutenticacionProvisionalService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/operador")
public class AccesoOperadorController {
    private final AutenticacionProvisionalService auth;
    public AccesoOperadorController(AutenticacionProvisionalService auth) { this.auth = auth; }
    @PostMapping("/acceso")
    public ResponseEntity<AccesoResponse> entrar(@RequestBody AccesoRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(
            new AccesoResponse(auth.entrar(request.negocioId(), request.tipo(), request.correo(), request.secreto())));
    }
    @PostMapping("/salir")
    public ResponseEntity<Void> salir(@RequestHeader(value = "X-Operador-Token", required = false) String token) {
        auth.cerrar(token);
        return ResponseEntity.noContent().build();
    }
}
