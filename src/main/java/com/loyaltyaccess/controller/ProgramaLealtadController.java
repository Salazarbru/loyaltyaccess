package com.loyaltyaccess.controller;

import com.loyaltyaccess.dto.ProgramaLealtadRequest;
import com.loyaltyaccess.dto.ProgramaLealtadResponse;
import com.loyaltyaccess.service.ProgramaLealtadService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/negocios/{negocioId}/programa-lealtad")
public class ProgramaLealtadController {
    private final ProgramaLealtadService service;

    public ProgramaLealtadController(ProgramaLealtadService service) {
        this.service = service;
    }

    /* TODO(issue #75): proteger con autenticación y autorización ROLE_DUENO,
       y comprobar que el dueño autenticado administra negocioId. */
    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public ProgramaLealtadResponse guardar(@PathVariable Long negocioId,
                                           @Valid @RequestBody ProgramaLealtadRequest request) {
        return ProgramaLealtadResponse.desde(service.guardar(negocioId, request));
    }

    @GetMapping
    public ProgramaLealtadResponse obtener(@PathVariable Long negocioId) {
        return ProgramaLealtadResponse.desde(service.obtener(negocioId));
    }
}
