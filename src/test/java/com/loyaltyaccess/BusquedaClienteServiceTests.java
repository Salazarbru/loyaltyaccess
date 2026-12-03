package com.loyaltyaccess;

import com.loyaltyaccess.entity.TarjetaCliente;
import com.loyaltyaccess.repository.TarjetaClienteRepository;
import com.loyaltyaccess.service.BusquedaClienteService;
import com.loyaltyaccess.service.OperadorAccessService;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BusquedaClienteServiceTests {
    private final TarjetaClienteRepository repo = mock(TarjetaClienteRepository.class);
    private final BusquedaClienteService service = new BusquedaClienteService(repo);

    private TarjetaCliente tarjeta() {
        TarjetaCliente t = new TarjetaCliente();
        t.setNombre("Ana"); t.setSaldo(22L); t.setNivel("Oro");
        return t;
    }

    @Test void losTresIdentificadoresDevuelvenLaMismaTarjeta() {
        TarjetaCliente t = tarjeta();
        when(repo.findByNegocioIdAndCodigoQr(1L, "qr-secreto")).thenReturn(Optional.of(t));
        when(repo.findByNegocioIdAndCodigoCorto(1L, "AB12")).thenReturn(Optional.of(t));
        when(repo.findFirstByNegocioIdAndTelefono(1L, "529991234567")).thenReturn(Optional.of(t));
        assertEquals("Ana", service.buscar(1L, "qr-secreto").nombre());
        assertEquals(22L, service.buscar(1L, "ab12").saldo());
        assertEquals("Oro", service.buscar(1L, "+52 999 123 4567").nivel());
    }

    @Test void telefonoInexistenteDevuelve404() {
        var error = assertThrows(ResponseStatusException.class, () -> service.buscar(1L, "9991234567"));
        assertEquals(404, error.getStatusCode().value());
    }

    @Test void otraEmpresaNoPuedeUsarTokenAjeno() {
        var acceso = new OperadorAccessService("1=un-token-muy-largo-12345;2=otro-token-muy-largo-67890");
        assertDoesNotThrow(() -> acceso.verificar(1L, "un-token-muy-largo-12345"));
        var error = assertThrows(ResponseStatusException.class,
                () -> acceso.verificar(2L, "un-token-muy-largo-12345"));
        assertEquals(403, error.getStatusCode().value());
    }
}
