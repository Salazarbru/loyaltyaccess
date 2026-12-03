package com.loyaltyaccess.controller;

import com.loyaltyaccess.entity.Dueno;
import com.loyaltyaccess.repository.DuenoRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint de prueba. Usuario es abstracta, así que la API crea un Dueno.
 * B04 reemplazará este endpoint por DTOs con hash de clave.
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final DuenoRepository duenoRepository;

    public UsuarioController(DuenoRepository duenoRepository) {
        this.duenoRepository = duenoRepository;
    }

    @PostMapping
    public Dueno crear(@RequestBody Dueno dueno) {
        return duenoRepository.save(dueno);
    }
}
