package com.loyaltyaccess.service;

import com.loyaltyaccess.dto.*;
import com.loyaltyaccess.entity.*;
import com.loyaltyaccess.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
public class TarjetaDigitalService {
    private final TarjetaClienteRepository tarjetas;
    private final ProgramaLealtadRepository programas;
    private final PremioRepository premios;
    private final com.loyaltyaccess.negocio.NegocioRepository negocios;

    public TarjetaDigitalService(TarjetaClienteRepository tarjetas, ProgramaLealtadRepository programas,
                                 PremioRepository premios,
                                 com.loyaltyaccess.negocio.NegocioRepository negocios) {
        this.tarjetas = tarjetas; this.programas = programas; this.premios = premios; this.negocios = negocios;
    }
    private String nombreNegocio(Long negocioId) {
        return negocios.findById(negocioId).map(com.loyaltyaccess.negocio.Negocio::getNombre).orElse("");
    }

    public ProgramaLealtad programa(Long negocioId) {
        return programas.findById(negocioId).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.CONFLICT, "Programa de lealtad no configurado"));
    }
    @Transactional(readOnly = true)
    public TarjetaDigitalResponse consultar(String codigo) {
        if (codigo == null || !codigo.matches("[A-Za-z0-9_-]{6,20}")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarjeta no encontrada");
        }
        TarjetaCliente tarjeta = tarjetas.findByCodigoCorto(codigo.toUpperCase(Locale.ROOT))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarjeta no encontrada"));
        ProgramaLealtad programa = programa(tarjeta.getNegocioId());
        List<PremioResumenResponse> resumen = listar(tarjeta, premios.findByNegocioIdAndActivoTrue(tarjeta.getNegocioId()));
        PremioResumenResponse siguiente = resumen.stream().filter(x -> !x.disponible())
            .min(Comparator.comparingLong(PremioResumenResponse::faltantes)).orElse(null);
        return new TarjetaDigitalResponse(nombreNegocio(tarjeta.getNegocioId()), programa.getNombre(),
            tarjeta.getCodigoQr(), tarjeta.getSaldo(), tarjeta.getNivel(), programa.getTipo().name(), resumen, siguiente);
    }
    @Transactional(readOnly = true)
    public List<PremioResumenResponse> premiosPara(Long negocioId, TarjetaCliente tarjeta) {
        return listar(tarjeta, premios.findByNegocioIdAndActivoTrue(negocioId));
    }
    private List<PremioResumenResponse> listar(TarjetaCliente tarjeta, List<Premio> todos) {
        return todos.stream()
            .filter(Premio::estaDisponible)
            .sorted(Comparator.comparing(Premio::getCostoPuntos))
            .map(p -> {
                boolean nivelOk = cumpleNivel(tarjeta.getNivel(), p.getNivelMinimo());
                long faltantes = Math.max(0, p.getCostoPuntos() - tarjeta.getSaldo());
                return new PremioResumenResponse(p.getId(), p.getNombre(), p.getCostoPuntos(), p.getNivelMinimo(),
                    nivelOk && faltantes == 0, faltantes);
            }).toList();
    }
    // Orden provisional de niveles. Reemplazar por las reglas de B20 cuando estén disponibles.
    public boolean cumpleNivel(String actual, String minimo) {
        if (minimo == null || minimo.isBlank()) return true;
        List<String> niveles = List.of("INICIAL", "BRONCE", "PLATA", "ORO");
        int requerido = niveles.indexOf(minimo.trim().toUpperCase(Locale.ROOT));
        int obtenido = niveles.indexOf(actual == null ? "" : actual.trim().toUpperCase(Locale.ROOT));
        return requerido >= 0 && obtenido >= requerido;
    }
}
