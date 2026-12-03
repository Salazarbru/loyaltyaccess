package com.loyaltyaccess.service;

import com.loyaltyaccess.dto.ClienteMostradorResponse;
import com.loyaltyaccess.entity.TarjetaCliente;
import com.loyaltyaccess.repository.TarjetaClienteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.Optional;

@Service
public class BusquedaClienteService {
    private final TarjetaClienteRepository repository;

    public BusquedaClienteService(TarjetaClienteRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public ClienteMostradorResponse buscar(Long negocioId, String entrada) {
        TarjetaCliente encontrada = encontrar(negocioId, entrada);
        return new ClienteMostradorResponse(encontrada.getNombre(), encontrada.getSaldo(), encontrada.getNivel());
    }

    @Transactional(readOnly = true)
    public TarjetaCliente encontrar(Long negocioId, String entrada) {
        if (entrada == null || entrada.isBlank() || entrada.length() > 200) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa un QR, código corto o teléfono válido");
        }
        String q = entrada.trim();
        Optional<TarjetaCliente> tarjeta = repository.findByNegocioIdAndCodigoQr(negocioId, q);
        if (tarjeta.isEmpty()) {
            tarjeta = repository.findByNegocioIdAndCodigoCorto(negocioId, q.toUpperCase(Locale.ROOT));
        }
        if (tarjeta.isEmpty() && q.matches("[+\\d\\s()\\-]{7,25}")) {
            String digitos = q.replaceAll("\\D", "");
            tarjeta = repository.findFirstByNegocioIdAndTelefono(negocioId, digitos);
        }
        return tarjeta.orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado en este negocio"));
    }
}
