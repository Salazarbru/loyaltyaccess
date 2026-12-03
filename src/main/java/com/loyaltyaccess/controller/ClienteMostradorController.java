package com.loyaltyaccess.controller;

import com.loyaltyaccess.dto.ClienteMostradorResponse;
import com.loyaltyaccess.service.BusquedaClienteService;
import com.loyaltyaccess.service.OperadorAccessService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/negocios/{id}/clientes")
public class ClienteMostradorController {
    private final BusquedaClienteService busqueda;
    private final OperadorAccessService acceso;

    public ClienteMostradorController(BusquedaClienteService busqueda, OperadorAccessService acceso) {
        this.busqueda = busqueda;
        this.acceso = acceso;
    }

    @GetMapping("/buscar")
    public ClienteMostradorResponse buscar(@PathVariable("id") Long negocioId,
            @RequestParam("q") String q,
            @RequestHeader(value = "X-Operador-Token", required = false) String token) {
        acceso.verificar(negocioId, token);
        return busqueda.buscar(negocioId, q);
    }
}
