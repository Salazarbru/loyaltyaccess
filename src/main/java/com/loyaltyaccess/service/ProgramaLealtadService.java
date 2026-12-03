package com.loyaltyaccess.service;

import com.loyaltyaccess.dto.ProgramaLealtadRequest;
import com.loyaltyaccess.entity.ProgramaLealtad;
import com.loyaltyaccess.repository.ProgramaLealtadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProgramaLealtadService {
    private final ProgramaLealtadRepository repository;

    public ProgramaLealtadService(ProgramaLealtadRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ProgramaLealtad guardar(Long negocioId, ProgramaLealtadRequest request) {
        if (!negocioId.equals(request.negocioId())) {
            throw new IllegalArgumentException("El negocio de la ruta no coincide con el negocio de la solicitud");
        }
        ProgramaLealtad programa = repository.findByNegocioId(negocioId)
                .orElseGet(() -> new ProgramaLealtad(request.nombre(), request.vigenciaMeses(),
                        request.intervaloMinVisitas(), request.tipo(), negocioId,
                        request.montoPorPunto(), request.topePorCompra(),
                        request.sellosPorVisita(), request.metaSellos()));
        if (programa.getId() != null) {
            programa.actualizar(request.nombre(), request.vigenciaMeses(), request.intervaloMinVisitas(),
                    request.tipo(), request.montoPorPunto(), request.topePorCompra(),
                    request.sellosPorVisita(), request.metaSellos());
        }
        return repository.save(programa);
    }

    @Transactional(readOnly = true)
    public ProgramaLealtad obtener(Long negocioId) {
        return repository.findByNegocioId(negocioId)
                .orElseThrow(() -> new ProgramaNoEncontradoException(negocioId));
    }

    public static class ProgramaNoEncontradoException extends RuntimeException {
        public ProgramaNoEncontradoException(Long negocioId) {
            super("No existe un programa de lealtad para el negocio " + negocioId);
        }
    }
}
