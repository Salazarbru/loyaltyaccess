package com.loyaltyaccess;

import com.loyaltyaccess.entity.*;
import com.loyaltyaccess.repository.*;
import com.loyaltyaccess.service.TarjetaDigitalService;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TarjetaDigitalServiceTests {
    private final TarjetaClienteRepository tarjetas = mock(TarjetaClienteRepository.class);
    private final ProgramaLealtadRepository programas = mock(ProgramaLealtadRepository.class);
    private final PremioRepository premios = mock(PremioRepository.class);
    private final com.loyaltyaccess.negocio.NegocioRepository negocios = mock(com.loyaltyaccess.negocio.NegocioRepository.class);
    private final TarjetaDigitalService service = new TarjetaDigitalService(tarjetas, programas, premios, negocios);

    @Test void devuelveSaldoQrPremiosYAvance() {
        TarjetaCliente cliente = new TarjetaCliente(); cliente.setNegocioId(3L); cliente.setCodigoQr("qr-aleatorio");
        cliente.setSaldo(20L); cliente.setNivel("Bronce");
        ProgramaLealtad programa = new ProgramaLealtad("Mis sellos", 12, 1, com.loyaltyaccess.entity.TipoAcumulacion.SELLOS, 3L, null, null, 1, 5);
        when(negocios.findById(3L)).thenReturn(java.util.Optional.of(new com.loyaltyaccess.negocio.Negocio("Cafetería", "General", null, com.loyaltyaccess.negocio.EstadoNegocio.ACTIVO, null)));
        Premio disponible = new PremioProducto(3L, "Café", 10L, 5, null, null, "Café");
        Premio siguiente = new PremioProducto(3L, "Pastel", 30L, 5, null, null, "Pastel");
        when(tarjetas.findByCodigoCorto("ABC12345")).thenReturn(Optional.of(cliente));
        when(programas.findById(3L)).thenReturn(Optional.of(programa));
        when(premios.findByNegocioIdAndActivoTrue(3L)).thenReturn(List.of(disponible,siguiente));
        var vista = service.consultar("abc12345");
        assertEquals("Cafetería",vista.nombreNegocio()); assertEquals("qr-aleatorio",vista.codigoQr());
        assertEquals(20,vista.saldo()); assertTrue(vista.premios().get(0).disponible());
        assertEquals(10,vista.siguientePremio().faltantes());
        verify(tarjetas,never()).findAll();
    }
    @Test void codigoInexistenteDevuelve404() {
        var error=assertThrows(ResponseStatusException.class,()->service.consultar("ZZZZ9999"));
        assertEquals(404,error.getStatusCode().value());
    }
}
