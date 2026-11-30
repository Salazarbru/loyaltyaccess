package com.loyaltyaccess.plantilla;

import com.loyaltyaccess.regla.ReglaAcumulacion;
import com.loyaltyaccess.regla.ReglaPorMonto;
import com.loyaltyaccess.regla.ReglaPorVisita;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.Objects;

@Component
public class FabricaReglas {

    private final PlantillaRepository plantillaRepository;
    private final ObjectMapper objectMapper;

    public FabricaReglas(PlantillaRepository plantillaRepository, ObjectMapper objectMapper) {
        this.plantillaRepository = Objects.requireNonNull(plantillaRepository);
        this.objectMapper = Objects.requireNonNull(objectMapper);
    }

    public ReglaAcumulacion crearDesdePlantilla(String plantilla) {
        if (plantilla == null || plantilla.isBlank()) {
            throw new PlantillaNoEncontradaException("Plantilla no encontrada: " + plantilla);
        }

        Plantilla entidad = plantillaRepository.findByCodigoIgnoreCase(plantilla.trim())
                .orElseThrow(() -> new PlantillaNoEncontradaException("Plantilla no encontrada: " + plantilla));

        return construirReglaDesdeEntidad(entidad);
    }

    public ReglaAcumulacion construirReglaDesdeEntidad(Plantilla entidad) {
        Objects.requireNonNull(entidad, "La plantilla no puede ser nula");
        try {
            JsonNode params = objectMapper.readTree(entidad.getParametrosJson());
            return switch (entidad.getTipo()) {
                case VISITA -> {
                    int sellosPorVisita = params.path("sellosPorVisita").asInt(1);
                    int metaSellos = params.path("metaSellos").asInt(10);
                    yield new ReglaPorVisita(sellosPorVisita, metaSellos);
                }
                case MONTO -> {
                    BigDecimal montoPorPunto = params.hasNonNull("montoPorPunto")
                            ? params.get("montoPorPunto").decimalValue()
                            : BigDecimal.TEN;
                    Integer topePorCompra = (!params.has("topePorCompra") || params.get("topePorCompra").isNull())
                            ? null
                            : params.get("topePorCompra").asInt();
                    yield new ReglaPorMonto(montoPorPunto, topePorCompra);
                }
            };
        } catch (Exception ex) {
            throw new IllegalStateException("Error al interpretar los parámetros JSON de la plantilla " + entidad.getCodigo(), ex);
        }
    }
}