
package com.loyaltyaccess.negocio;

import com.loyaltyaccess.TokensDePrueba;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SuspensionNegocioTest {
    private String adminToken, duenoToken, cajeroToken;

    private List<Negocio> negocios;
    private AtomicLong secuencia;
    private NegocioRepository repositoryStub;
    private NegocioService service;
    private NegocioController controller;

    @BeforeEach
    void setUp() {
        negocios = new ArrayList<>();
        secuencia = new AtomicLong(1);

        repositoryStub = (NegocioRepository) java.lang.reflect.Proxy.newProxyInstance(
                NegocioRepository.class.getClassLoader(),
                new Class<?>[]{NegocioRepository.class},
                (proxy, method, args) -> {
                    String name = method.getName();

                    if ("findAll".equals(name)) {
                        return List.copyOf(negocios);
                    }

                    if ("findById".equals(name) && args != null
                            && args[0] instanceof Long id) {
                        return negocios.stream()
                                .filter(n -> id.equals(n.getId()))
                                .findFirst();
                    }

                    if ("save".equals(name) && args != null
                            && args[0] instanceof Negocio n) {
                        if (n.getId() == null) {
                            n.setId(secuencia.getAndIncrement());
                            negocios.add(n);
                        }
                        return n;
                    }

                    throw new UnsupportedOperationException(
                            "Método no stubbeado: " + name
                    );
                }
        );

        service = new NegocioService(repositoryStub);
        var auth = com.loyaltyaccess.TokensDePrueba.auth();
        adminToken = com.loyaltyaccess.TokensDePrueba.admin(auth);
        duenoToken = com.loyaltyaccess.TokensDePrueba.dueno(auth);
        cajeroToken = com.loyaltyaccess.TokensDePrueba.cajero(auth);
        controller = new NegocioController(service, auth);
    }

    @Test
    void suspenderBloquearCompraYReactivarNegocio() {
        Negocio creado = service.crear("Café Mérida", "Cafetería");
        Long id = creado.getId();

        // Un negocio nuevo queda pendiente (B06): el administrador lo aprueba antes de operar.
        service.aprobar(id);

        // El negocio activo permite realizar operaciones.
        service.validarOperacionActiva(id);

        // No se permite suspender sin proporcionar un motivo válido.
        assertThrows(IllegalArgumentException.class,
                () -> service.suspenderNegocio(id, "   "));

        // El administrador suspende el negocio.
        NegocioService.RespuestaNegocio suspendido =
                controller.suspenderNegocio(
                        id,
                        new NegocioController.SolicitudSuspension(
                                "Múltiples registros atípicos"
                        ),
                        adminToken
                );

        assertEquals(EstadoNegocio.SUSPENDIDO, suspendido.estado());
        assertTrue(suspendido.suspendido());
        assertEquals(
                "Múltiples registros atípicos",
                suspendido.motivoSuspension()
        );

        // Dueño y cajero pueden consultar el estado del negocio.
        assertTrue(controller.consultar(id, duenoToken).suspendido());
        assertTrue(controller.consultar(id, cajeroToken).suspendido());

        // Un negocio suspendido no permite realizar operaciones.
        NegocioSuspendidoException bloqueado = assertThrows(
                NegocioSuspendidoException.class,
                () -> service.validarOperacionActiva(id)
        );

        assertEquals("negocio suspendido", bloqueado.getMessage());

        // El administrador reactiva el negocio.
        NegocioService.RespuestaNegocio reactivado =
                controller.reactivarNegocio(id, adminToken);

        assertEquals(EstadoNegocio.ACTIVO, reactivado.estado());
        assertFalse(reactivado.suspendido());

        // El negocio vuelve a permitir operaciones.
        service.validarOperacionActiva(id);
    }

    @Test
    void duenoOCajeroReciben403AlSuspenderOReactivar() {
        Negocio creado = service.crear("Tacos Centro", "Comida");
        Long id = creado.getId();

        // El dueño no puede suspender.
        ResponseStatusException exDueno = assertThrows(
                ResponseStatusException.class,
                () -> controller.suspenderNegocio(
                        id,
                        new NegocioController.SolicitudSuspension("Prueba"),
                        duenoToken
                )
        );

        assertEquals(HttpStatus.FORBIDDEN, exDueno.getStatusCode());

        // El cajero no puede reactivar.
        ResponseStatusException exCajero = assertThrows(
                ResponseStatusException.class,
                () -> controller.reactivarNegocio(id, cajeroToken)
        );

        assertEquals(HttpStatus.FORBIDDEN, exCajero.getStatusCode());
    }

    @Test
    void negocioInexistenteNoPuedeSuspenderse() {
        assertThrows(
                NegocioNoEncontradoException.class,
                () -> service.suspenderNegocio(999L, "Motivo de prueba")
        );
    }

    @Test
    void negocioInexistenteNoPuedeReactivarse() {
        assertThrows(
                NegocioNoEncontradoException.class,
                () -> service.reactivarNegocio(999L)
        );
    }

    @Test
    void administradorNoPuedeSuspenderSinMotivo() {
        Negocio creado = service.crear("Café Centro", "Cafetería");

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.suspenderNegocio(
                        creado.getId(),
                        new NegocioController.SolicitudSuspension(" "),
                        adminToken
                )
        );
    }
}
