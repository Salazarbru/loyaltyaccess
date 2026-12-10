package com.loyaltyaccess.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Service
public class OperadorAccessService {

    private final String configuredTokens;
    private final AutenticacionProvisionalService sesiones;

    @Autowired
    public OperadorAccessService(
            @Value("${loyalty.operador.tokens:}") String configuredTokens,
            AutenticacionProvisionalService sesiones) {
        this.configuredTokens = configuredTokens;
        this.sesiones = sesiones;
    }

    // Constructor para las pruebas existentes de B11.
    public OperadorAccessService(String configuredTokens) {
        this.configuredTokens = configuredTokens;
        this.sesiones = null;
    }

    // Acceso general: permite CAJERO y DUENO.
    public void verificar(Long negocioId, String providedToken) {
        if (negocioId == null || providedToken == null || providedToken.isBlank()) {
            throw forbidden();
        }

        if (sesiones != null && sesiones.valida(negocioId, providedToken)) {
            return;
        }

        for (String entry : configuredTokens.split(";")) {
            String[] pair = entry.trim().split("=", 2);

            if (pair.length != 2
                    || !pair[0].trim().equals(negocioId.toString())) {
                continue;
            }

            String expected = pair[1].trim();

            if (expected.length() < 16) {
                break;
            }

            if (MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8),
                    providedToken.getBytes(StandardCharsets.UTF_8))) {
                return;
            }
        }

        throw forbidden();
    }

    // Acceso exclusivo para sesiones autenticadas como DUENO.
    public void verificarDueno(Long negocioId, String providedToken) {
        if (negocioId == null
                || providedToken == null
                || providedToken.isBlank()
                || sesiones == null
                || !sesiones.esDueno(negocioId, providedToken)) {
            throw forbidden();
        }
    }

    private ResponseStatusException forbidden() {
        return new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Operador no autorizado para este negocio"
        );
    }
}
