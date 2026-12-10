package com.loyaltyaccess.controller;

import com.loyaltyaccess.dto.TarjetaDigitalResponse;
import com.loyaltyaccess.service.TarjetaDigitalService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class TarjetaDigitalController {
    private final TarjetaDigitalService service;
    public TarjetaDigitalController(TarjetaDigitalService service) { this.service = service; }
    @GetMapping("/tarjeta/{codigoCorto}")
    public String pantalla(@PathVariable String codigoCorto) {
        return "forward:/tarjeta.html";
    }
    @GetMapping("/api/tarjetas/{codigoCorto}")
    @ResponseBody
    public ResponseEntity<TarjetaDigitalResponse> datos(@PathVariable String codigoCorto) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.consultar(codigoCorto));
    }
}
