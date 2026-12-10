package com.loyaltyaccess.plantilla;

import com.loyaltyaccess.TokensDePrueba;
import com.loyaltyaccess.regla.ReglaAcumulacion;
import com.loyaltyaccess.regla.ReglaPorVisita;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlantillasFabricaTest {
    private String adminToken, duenoToken;

    private List<Plantilla> almacenamiento;
    private AtomicLong secuencia;
    private PlantillaRepository repositoryStub;
    private FabricaReglas fabricaReglas;
    private PlantillaController controller;

    @BeforeEach
    void setUp() {
        almacenamiento = new ArrayList<>();
        secuencia = new AtomicLong(1);

        Plantilla cafe = new Plantilla("CAFE_SELLOS", "Café: 1 sello por visita", TipoReglaPlantilla.VISITA,
                "{\"sellosPorVisita\":1,\"metaSellos\":10}", true);
        cafe.setId(secuencia.getAndIncrement());

        Plantilla tienda = new Plantilla("TIENDA_PUNTOS_10", "Tienda: 1 punto por cada $10", TipoReglaPlantilla.MONTO,
                "{\"montoPorPunto\":10,\"topePorCompra\":null}", true);
        tienda.setId(secuencia.getAndIncrement());

        almacenamiento.add(cafe);
        almacenamiento.add(tienda);

        repositoryStub = (PlantillaRepository) java.lang.reflect.Proxy.newProxyInstance(
                PlantillaRepository.class.getClassLoader(),
                new Class<?>[]{PlantillaRepository.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("findAll".equals(name)) {
                        return List.copyOf(almacenamiento);
                    }
                    if ("findByCodigoIgnoreCase".equals(name) && args != null && args[0] instanceof String cod) {
                        return almacenamiento.stream()
                                .filter(p -> p.getCodigo().equalsIgnoreCase(cod))
                                .findFirst();
                    }
                    if ("existsByCodigoIgnoreCase".equals(name) && args != null && args[0] instanceof String cod) {
                        return almacenamiento.stream()
                                .anyMatch(p -> p.getCodigo().equalsIgnoreCase(cod));
                    }
                    if ("findById".equals(name) && args != null && args[0] instanceof Long id) {
                        Optional<Plantilla> found = almacenamiento.stream()
                                .filter(p -> id.equals(p.getId()))
                                .findFirst();
                        return found;
                    }
                    if ("save".equals(name) && args != null && args[0] instanceof Plantilla p) {
                        if (p.getId() == null) {
                            p.setId(secuencia.getAndIncrement());
                            almacenamiento.add(p);
                        }
                        return p;
                    }
                    throw new UnsupportedOperationException("Método no stubbeado: " + name);
                }
        );

        fabricaReglas = new FabricaReglas(repositoryStub, new ObjectMapper());
        var auth = com.loyaltyaccess.TokensDePrueba.auth();
    adminToken = com.loyaltyaccess.TokensDePrueba.admin(auth);
    duenoToken = com.loyaltyaccess.TokensDePrueba.dueno(auth);
    controller = new PlantillaController(repositoryStub, fabricaReglas, auth);
    }

    @Test
    void crearDesdePlantillaCafeSellosDevuelveReglaPorVisita() {
        ReglaAcumulacion regla = fabricaReglas.crearDesdePlantilla("CAFE_SELLOS");
        assertInstanceOf(ReglaPorVisita.class, regla);
        ReglaPorVisita porVisita = (ReglaPorVisita) regla;
        assertEquals(1, porVisita.getSellosPorVisita());
        assertEquals(10, porVisita.getMetaSellos());
    }

    @Test
    void duenoPuedeListarPeroRecibe403AlCrearOModificar() {
        List<Plantilla> lista = controller.listar(duenoToken);
        assertEquals(2, lista.size());
        assertTrue(lista.stream().anyMatch(p -> p.getNombre().equals("Café: 1 sello por visita")));
        assertTrue(lista.stream().anyMatch(p -> p.getNombre().equals("Tienda: 1 punto por cada $10")));

        ResponseStatusException exCrear = assertThrows(ResponseStatusException.class, () ->
                controller.crear(new PlantillaController.SolicitudPlantilla(
                        "GYM_VISITA", "Gimnasio", TipoReglaPlantilla.VISITA,
                        "{\"sellosPorVisita\":1,\"metaSellos\":12}", true), duenoToken)
        );
        assertEquals(HttpStatus.FORBIDDEN, exCrear.getStatusCode());

        ResponseStatusException exEditar = assertThrows(ResponseStatusException.class, () ->
                controller.actualizar(1L, new PlantillaController.SolicitudPlantilla(
                        null, "Nuevo nombre", null, null, null), duenoToken)
        );
        assertEquals(HttpStatus.FORBIDDEN, exEditar.getStatusCode());
    }

    @Test
    void adminPuedeCrearYModificarPlantilla() {
        var creada = controller.crear(new PlantillaController.SolicitudPlantilla(
                "PANADERIA_SELLOS", "Panadería: 1 sello por visita", TipoReglaPlantilla.VISITA,
                "{\"sellosPorVisita\":1,\"metaSellos\":8}", true), adminToken);
        assertEquals(HttpStatus.CREATED, creada.getStatusCode());

        Plantilla editada = controller.actualizar(creada.getBody().getId(),
                new PlantillaController.SolicitudPlantilla(
                        null, "Panadería: meta 6 sellos", null,
                        "{\"sellosPorVisita\":1,\"metaSellos\":6}", true), adminToken);
        assertEquals("Panadería: meta 6 sellos", editada.getNombre());
    }

    @Test
    void plantillaInexistenteDevuelve404() {
        assertThrows(PlantillaNoEncontradaException.class, () ->
                fabricaReglas.crearDesdePlantilla("NO_EXISTE"));

        var respuesta = controller.manejarNoEncontrada(
                new PlantillaNoEncontradaException("Plantilla no encontrada: NO_EXISTE"));
        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
    }
}