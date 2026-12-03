package com.loyaltyaccess.controller;

import com.loyaltyaccess.dto.*;
import com.loyaltyaccess.service.*;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/negocios/{id}")
public class OperacionMostradorController {
    private final OperacionMostradorService operaciones;
    private final OperadorAccessService acceso;
    public OperacionMostradorController(OperacionMostradorService operaciones, OperadorAccessService acceso) {
        this.operaciones = operaciones; this.acceso = acceso;
    }
    @GetMapping("/premios/canjeables")
    public ResponseEntity<List<PremioResumenResponse>> premios(@PathVariable Long id, @RequestParam String q,
        @RequestHeader(value = "X-Operador-Token", required = false) String token) {
        acceso.verificar(id, token);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(operaciones.listarPremios(id, q));
    }
    @PostMapping("/compras")
    public ResponseEntity<OperacionResponse> compra(@PathVariable Long id, @RequestBody CompraRequest request,
        @RequestHeader(value = "X-Operador-Token", required = false) String token,
        @RequestHeader(value = "Idempotency-Key", required = false) String clave) {
        acceso.verificar(id, token);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(operaciones.registrarCompra(id, request, clave));
    }
    @PostMapping("/canjes")
    public ResponseEntity<OperacionResponse> canje(@PathVariable Long id, @RequestBody CanjeRequest request,
        @RequestHeader(value = "X-Operador-Token", required = false) String token,
        @RequestHeader(value = "Idempotency-Key", required = false) String clave) {
        acceso.verificar(id, token);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(operaciones.canjear(id, request, clave));
    }
}
