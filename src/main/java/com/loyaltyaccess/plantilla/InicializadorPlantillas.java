package com.loyaltyaccess.plantilla;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class InicializadorPlantillas implements CommandLineRunner {

    private final PlantillaRepository plantillaRepository;

    public InicializadorPlantillas(PlantillaRepository plantillaRepository) {
        this.plantillaRepository = plantillaRepository;
    }

    @Override
    public void run(String... args) {
        if (!plantillaRepository.existsByCodigoIgnoreCase("CAFE_SELLOS")) {
            plantillaRepository.save(new Plantilla(
                    "CAFE_SELLOS",
                    "Café: 1 sello por visita",
                    TipoReglaPlantilla.VISITA,
                    "{\"sellosPorVisita\":1,\"metaSellos\":10}",
                    true
            ));
        }

        if (!plantillaRepository.existsByCodigoIgnoreCase("TIENDA_PUNTOS_10")) {
            plantillaRepository.save(new Plantilla(
                    "TIENDA_PUNTOS_10",
                    "Tienda: 1 punto por cada $10",
                    TipoReglaPlantilla.MONTO,
                    "{\"montoPorPunto\":10,\"topePorCompra\":null}",
                    true
            ));
        }
    }
}