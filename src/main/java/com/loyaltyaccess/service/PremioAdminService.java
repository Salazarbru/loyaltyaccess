package com.loyaltyaccess.service;

import com.loyaltyaccess.dto.PremioAdminRequest;
import com.loyaltyaccess.dto.PremioAdminResponse;
import com.loyaltyaccess.entity.Premio;
import com.loyaltyaccess.entity.PremioProducto;
import com.loyaltyaccess.entity.PremioDescPorcentaje;
import com.loyaltyaccess.entity.PremioDescMonto;
import com.loyaltyaccess.repository.PremioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
public class PremioAdminService {

    private final PremioRepository premios;

    public PremioAdminService(PremioRepository premios) {
        this.premios = premios;
    }

    @Transactional(readOnly = true)
    public List<PremioAdminResponse> listar(Long negocioId) {
        validarNegocio(negocioId);

        return premios.findByNegocioId(negocioId)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional
    public PremioAdminResponse crear(Long negocioId, PremioAdminRequest request) {
        validarNegocio(negocioId);
        validarRequest(request);

        String tipo = normalizarTipo(request.tipo());

        Premio premio = switch (tipo) {
            case "PRODUCTO" -> new PremioProducto(
                    negocioId,
                    limpiar(request.nombre()),
                    request.costoPuntos(),
                    request.existencias(),
                    request.vigenciaHasta(),
                    limpiarOpcional(request.nivelMinimo()),
                    limpiar(request.producto())
            );

            case "DESCUENTO_PORCENTAJE" -> new PremioDescPorcentaje(
                    negocioId,
                    limpiar(request.nombre()),
                    request.costoPuntos(),
                    request.existencias(),
                    request.vigenciaHasta(),
                    limpiarOpcional(request.nivelMinimo()),
                    request.porcentaje()
            );

            case "DESCUENTO_MONTO" -> new PremioDescMonto(
                    negocioId,
                    limpiar(request.nombre()),
                    request.costoPuntos(),
                    request.existencias(),
                    request.vigenciaHasta(),
                    limpiarOpcional(request.nivelMinimo()),
                    request.monto()
            );

            default -> throw error(
                    HttpStatus.BAD_REQUEST,
                    "Tipo de premio no válido"
            );
        };

        return convertir(premios.save(premio));
    }

    @Transactional
    public PremioAdminResponse actualizar(
            Long negocioId,
            Long premioId,
            PremioAdminRequest request) {

        validarNegocio(negocioId);
        validarRequest(request);

        Premio premio = buscarPropio(negocioId, premioId);
        String tipo = normalizarTipo(request.tipo());

        if (!tipo.equals(obtenerTipo(premio))) {
            throw error(
                    HttpStatus.BAD_REQUEST,
                    "No se puede cambiar el tipo de un premio existente"
            );
        }

        premio.setNombre(limpiar(request.nombre()));
        premio.setCostoPuntos(request.costoPuntos());
        premio.setExistencias(request.existencias());
        premio.setVigenciaHasta(request.vigenciaHasta());
        premio.setNivelMinimo(limpiarOpcional(request.nivelMinimo()));

        if (premio instanceof PremioProducto producto) {
            producto.setProducto(limpiar(request.producto()));
        } else if (premio instanceof PremioDescPorcentaje porcentaje) {
            porcentaje.setPorcentaje(request.porcentaje());
        } else if (premio instanceof PremioDescMonto monto) {
            monto.setMonto(request.monto());
        }

        return convertir(premios.save(premio));
    }

    @Transactional
    public PremioAdminResponse cambiarEstado(
            Long negocioId,
            Long premioId,
            boolean activo) {

        validarNegocio(negocioId);

        Premio premio = buscarPropio(negocioId, premioId);
        premio.setActivo(activo);

        return convertir(premios.save(premio));
    }

    private Premio buscarPropio(Long negocioId, Long premioId) {
        if (premioId == null || premioId < 1) {
            throw error(HttpStatus.BAD_REQUEST, "Identificador de premio no válido");
        }

        return premios.findByIdAndNegocioId(premioId, negocioId)
                .orElseThrow(() -> error(
                        HttpStatus.NOT_FOUND,
                        "No se encontró el premio en este negocio"
                ));
    }

    private void validarNegocio(Long negocioId) {
        if (negocioId == null || negocioId < 1) {
            throw error(HttpStatus.BAD_REQUEST, "Identificador de negocio no válido");
        }
    }

    private void validarRequest(PremioAdminRequest request) {
        if (request == null) {
            throw error(HttpStatus.BAD_REQUEST, "Los datos del premio son obligatorios");
        }

        if (request.tipo() == null || request.tipo().isBlank()) {
            throw error(HttpStatus.BAD_REQUEST, "El tipo de premio es obligatorio");
        }

        if (request.nombre() == null
                || request.nombre().isBlank()
                || request.nombre().strip().length() > 150) {
            throw error(HttpStatus.BAD_REQUEST, "El nombre debe contener entre 1 y 150 caracteres");
        }

        if (request.costoPuntos() == null || request.costoPuntos() <= 0) {
            throw error(HttpStatus.BAD_REQUEST, "El costo en puntos debe ser positivo");
        }

        if (request.existencias() == null || request.existencias() < 0) {
            throw error(HttpStatus.BAD_REQUEST, "Las existencias no pueden ser negativas");
        }

        String tipo = normalizarTipo(request.tipo());

        switch (tipo) {
            case "PRODUCTO" -> {
                if (request.producto() == null
                        || request.producto().isBlank()
                        || request.producto().strip().length() > 150) {
                    throw error(HttpStatus.BAD_REQUEST, "El producto es obligatorio y debe tener como máximo 150 caracteres");
                }
            }
            case "DESCUENTO_PORCENTAJE" -> {
                BigDecimal porcentaje = request.porcentaje();

                if (porcentaje == null
                        || porcentaje.compareTo(BigDecimal.ZERO) <= 0
                        || porcentaje.compareTo(new BigDecimal("100")) > 0
                        || porcentaje.scale() > 2
                        || porcentaje.precision() > 5) {
                    throw error(HttpStatus.BAD_REQUEST, "El porcentaje debe ser mayor que 0, máximo 100 y tener hasta 2 decimales");
                }
            }
            case "DESCUENTO_MONTO" -> {
                BigDecimal monto = request.monto();

                if (monto == null
                        || monto.compareTo(BigDecimal.ZERO) <= 0
                        || monto.scale() > 2
                        || monto.precision() > 12) {
                    throw error(HttpStatus.BAD_REQUEST, "El monto debe ser positivo y tener hasta 2 decimales");
                }
            }
            default -> throw error(HttpStatus.BAD_REQUEST, "Tipo de premio no válido");
        }
    }

    private String normalizarTipo(String tipo) {
        return tipo == null
                ? ""
                : tipo.strip().toUpperCase(Locale.ROOT);
    }

    private String obtenerTipo(Premio premio) {
        if (premio instanceof PremioProducto) {
            return "PRODUCTO";
        }
        if (premio instanceof PremioDescPorcentaje) {
            return "DESCUENTO_PORCENTAJE";
        }
        if (premio instanceof PremioDescMonto) {
            return "DESCUENTO_MONTO";
        }

        throw error(HttpStatus.INTERNAL_SERVER_ERROR, "Tipo de premio desconocido");
    }

    private PremioAdminResponse convertir(Premio premio) {
        String tipo = obtenerTipo(premio);
        String producto = null;
        BigDecimal porcentaje = null;
        BigDecimal monto = null;

        if (premio instanceof PremioProducto p) {
            producto = p.getProducto();
        } else if (premio instanceof PremioDescPorcentaje p) {
            porcentaje = p.getPorcentaje();
        } else if (premio instanceof PremioDescMonto p) {
            monto = p.getMonto();
        }

        return new PremioAdminResponse(
                premio.getId(),
                tipo,
                premio.getNombre(),
                premio.getCostoPuntos(),
                premio.getExistencias(),
                premio.getVigenciaHasta(),
                premio.getNivelMinimo(),
                premio.isActivo(),
                premio.estaDisponible(),
                producto,
                porcentaje,
                monto
        );
    }

    private String limpiar(String valor) {
        return valor.strip();
    }

    private String limpiarOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.strip();
    }

    private ResponseStatusException error(HttpStatus status, String mensaje) {
        return new ResponseStatusException(status, mensaje);
    }
}
