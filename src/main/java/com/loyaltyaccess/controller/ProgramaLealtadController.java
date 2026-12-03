package com.loyaltyaccess.controller;

import com.loyaltyaccess.dto.ProgramaLealtadRequest;
import com.loyaltyaccess.dto.ProgramaLealtadResponse;
import com.loyaltyaccess.service.AutenticacionProvisionalService;
import com.loyaltyaccess.service.ProgramaLealtadService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/negocios/{negocioId}/programa-lealtad")
public class ProgramaLealtadController {
    private final ProgramaLealtadService service;
    private final AutenticacionProvisionalService auth;

    public ProgramaLealtadController(ProgramaLealtadService service, AutenticacionProvisionalService auth) {
        this.service = service;
        this.auth = auth;
    }

    /* Solo el dueño con sesión activa en este negocio puede cambiar el programa (RNF1, RNF22). */
    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public ProgramaLealtadResponse guardar(@PathVariable Long negocioId,
                                           @RequestHeader(value = "X-Operador-Token", required = false) String token,
                                           @Valid @RequestBody ProgramaLealtadRequest request) {
        if (!auth.esDueno(negocioId, token)) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo el dueño del negocio puede configurar el programa");
        }
        return ProgramaLealtadResponse.desde(service.guardar(negocioId, request));
    }

    @GetMapping
    public ProgramaLealtadResponse obtener(@PathVariable Long negocioId) {
        return ProgramaLealtadResponse.desde(service.obtener(negocioId));
    }
}
