package com.loyaltyaccess.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AutenticacionProvisionalService {

    private record Sesion(long negocioId, String tipo, Instant vence) {}
    private record Intentos(int fallos, Instant bloquearHasta) {}

    private final Map<String, Sesion> sesiones = new ConcurrentHashMap<>();
    private final Map<String, Intentos> intentos = new ConcurrentHashMap<>();

    private final String cajeros;
    private final String duenos;
    private final SecureRandom aleatorio = new SecureRandom();

    public AutenticacionProvisionalService(
            @Value("${loyalty.auth.cajeros:}") String cajeros,
            @Value("${loyalty.auth.duenos:}") String duenos) {
        this.cajeros = cajeros;
        this.duenos = duenos;
    }

    public String entrar(Long negocioId, String tipo, String correo, String secreto) {
        if (negocioId == null || negocioId < 1
                || secreto == null || secreto.isBlank() || secreto.length() > 128
                || tipo == null || !(tipo.equals("CAJERO") || tipo.equals("DUENO"))) {
            throw denegado();
        }

        String claveIntentos = negocioId + ":" + tipo;
        Intentos estado = intentos.get(claveIntentos);

        if (estado != null && estado.bloquearHasta().isAfter(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Demasiados intentos. Prueba más tarde"
            );
        }

        String hash = tipo.equals("CAJERO")
                ? buscar(cajeros, negocioId.toString())
                : buscar(
                        duenos,
                        negocioId + "|" + (correo == null
                                ? ""
                                : correo.strip().toLowerCase(Locale.ROOT))
                );

        if (hash == null || !HashCredencial.coincide(secreto.toCharArray(), hash)) {
            int fallos = estado == null ? 1 : estado.fallos() + 1;

            intentos.put(
                    claveIntentos,
                    new Intentos(
                            fallos,
                            fallos >= 5
                                    ? Instant.now().plusSeconds(300)
                                    : Instant.EPOCH
                    )
            );

            throw denegado();
        }

        intentos.remove(claveIntentos);

        byte[] random = new byte[32];
        aleatorio.nextBytes(random);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(random);

        sesiones.put(
                token,
                new Sesion(
                        negocioId,
                        tipo,
                        Instant.now().plusSeconds(4 * 3600)
                )
        );

        return token;
    }

    public boolean valida(Long negocioId, String token) {
        if (negocioId == null || token == null) {
            return false;
        }

        Sesion sesion = sesiones.get(token);

        if (sesion == null) {
            return false;
        }

        if (sesion.vence().isBefore(Instant.now())) {
            sesiones.remove(token);
            return false;
        }

        return sesion.negocioId() == negocioId;
    }

    public boolean esDueno(Long negocioId, String token) {
        if (!valida(negocioId, token)) {
            return false;
        }

        Sesion sesion = sesiones.get(token);

        return sesion != null && "DUENO".equals(sesion.tipo());
    }

    public void cerrar(String token) {
        if (token != null) {
            sesiones.remove(token);
        }
    }

    private String buscar(String entries, String clave) {
        for (String e : entries.split(";")) {
            String[] p = e.split("=", 2);

            if (p.length == 2 && p[0].trim().equalsIgnoreCase(clave)) {
                return p[1].trim();
            }
        }

        return null;
    }

    private ResponseStatusException denegado() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Credenciales inválidas"
        );
    }
}
