package com.loyaltyaccess.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.loyaltyaccess.repository.CajeroRepository;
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
    private final String admin;
    private final CajeroRepository cajerosDb;
    private final PasswordEncoder encoder;
    private final SecureRandom aleatorio = new SecureRandom();

    @Autowired
    public AutenticacionProvisionalService(
            @Value("${loyalty.auth.cajeros:}") String cajeros,
            @Value("${loyalty.auth.duenos:}") String duenos,
            @Value("${loyalty.auth.admin:}") String admin,
            CajeroRepository cajerosDb,
            PasswordEncoder encoder) {
        this.cajeros = cajeros;
        this.duenos = duenos;
        this.admin = admin;
        this.cajerosDb = cajerosDb;
        this.encoder = encoder;
    }

    /** Constructor sin base de datos ni administrador (pruebas y configuración mínima). */
    public AutenticacionProvisionalService(String cajeros, String duenos) {
        this(cajeros, duenos, "", null, null);
    }

    public String entrar(Long negocioId, String tipo, String correo, String secreto) {
        boolean esAdmin = "ADMIN".equals(tipo);
        if ((!esAdmin && (negocioId == null || negocioId < 1))
                || secreto == null || secreto.isBlank() || secreto.length() > 128
                || tipo == null || !(tipo.equals("CAJERO") || tipo.equals("DUENO") || esAdmin)) {
            throw denegado();
        }
        if (esAdmin) {
            negocioId = 0L;
        }

        String claveIntentos = negocioId + ":" + tipo;
        Intentos estado = intentos.get(claveIntentos);

        if (estado != null && estado.bloquearHasta().isAfter(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Demasiados intentos. Prueba más tarde"
            );
        }

        String hash = tipo.equals("ADMIN")
                ? (admin == null || admin.isBlank() ? null : admin.strip())
                : tipo.equals("CAJERO")
                ? buscar(cajeros, negocioId.toString())
                : buscar(
                        duenos,
                        negocioId + "|" + (correo == null
                                ? ""
                                : correo.strip().toLowerCase(Locale.ROOT))
                );

        boolean valido = (hash != null && HashCredencial.coincide(secreto.toCharArray(), hash))
                || coincideEnBaseDeDatos(negocioId, tipo, secreto);
        if (!valido) {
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

    /** Rol de la sesión activa: ADMIN_PLATAFORMA, DUENO o CAJERO. Null si no hay sesión válida. */
    public String rolDe(String token) {
        if (token == null) return null;
        Sesion sesion = sesiones.get(token);
        if (sesion == null || sesion.vence().isBefore(Instant.now())) return null;
        return switch (sesion.tipo()) {
            case "ADMIN" -> "ADMIN_PLATAFORMA";
            case "DUENO" -> "DUENO";
            case "CAJERO" -> "CAJERO";
            default -> null;
        };
    }

    public boolean esAdmin(String token) {
        return "ADMIN_PLATAFORMA".equals(rolDe(token));
    }

    /** Verifica el PIN contra los cajeros activos del negocio guardados en la base de datos (B18). */
    private boolean coincideEnBaseDeDatos(Long negocioId, String tipo, String secreto) {
        if (!"CAJERO".equals(tipo) || cajerosDb == null || encoder == null) return false;
        return cajerosDb.findByNegocioIdAndActivoTrue(negocioId).stream()
                .anyMatch(c -> c.getPinHash() != null && encoder.matches(secreto, c.getPinHash()));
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
