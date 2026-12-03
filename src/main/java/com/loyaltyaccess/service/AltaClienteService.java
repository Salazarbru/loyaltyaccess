package com.loyaltyaccess.service;

import com.loyaltyaccess.dto.AltaClienteResponse;
import com.loyaltyaccess.entity.TarjetaCliente;
import com.loyaltyaccess.negocio.NegocioService;
import com.loyaltyaccess.repository.TarjetaClienteRepository;
import java.security.SecureRandom;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Alta de clientes con su tarjeta digital (RF4, RF5, RF6, RNF5, RNF10).
 * Los códigos son aleatorios y únicos; nunca contienen nombre ni teléfono.
 */
@Service
public class AltaClienteService {

	private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
	private static final int LARGO_CORTO = 8;
	private static final int LARGO_QR = 24;
	private static final int INTENTOS = 10;

	private final TarjetaClienteRepository tarjetas;
	private final NegocioService negocios;
	private final SecureRandom aleatorio = new SecureRandom();

	public AltaClienteService(TarjetaClienteRepository tarjetas, NegocioService negocios) {
		this.tarjetas = tarjetas;
		this.negocios = negocios;
	}

	@Transactional
	public AltaClienteResponse registrar(Long negocioId, String nombre, String telefono) {
		negocios.validarOperacionActiva(negocioId);
		String nombreLimpio = nombre == null ? "" : nombre.trim();
		if (nombreLimpio.isEmpty() || nombreLimpio.length() > 80) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio (máximo 80 caracteres)");
		}
		String tel = telefono == null ? "" : telefono.replaceAll("[\\s-]", "");
		if (!tel.matches("\\+?\\d{7,15}")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El teléfono no es válido");
		}
		if (tarjetas.existsByNegocioIdAndTelefono(negocioId, tel)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
				"Ya existe un cliente con ese teléfono en este negocio");
		}

		TarjetaCliente tarjeta = new TarjetaCliente();
		tarjeta.setNegocioId(negocioId);
		tarjeta.setNombre(nombreLimpio);
		tarjeta.setTelefono(tel);
		tarjeta.setCodigoCorto(generarUnico(LARGO_CORTO, true));
		tarjeta.setCodigoQr(generarUnico(LARGO_QR, false));
		TarjetaCliente guardada = tarjetas.save(tarjeta);
		return new AltaClienteResponse(guardada.getId(), guardada.getNombre(),
			guardada.getCodigoCorto(), guardada.getCodigoQr());
	}

	private String generarUnico(int largo, boolean corto) {
		for (int i = 0; i < INTENTOS; i++) {
			String candidato = aleatorio(largo);
			boolean existe = corto ? tarjetas.existsByCodigoCorto(candidato) : tarjetas.existsByCodigoQr(candidato);
			if (!existe) return candidato;
		}
		throw new IllegalStateException("No se pudo generar un código único");
	}

	private String aleatorio(int largo) {
		StringBuilder sb = new StringBuilder(largo);
		for (int i = 0; i < largo; i++) {
			sb.append(ALFABETO.charAt(aleatorio.nextInt(ALFABETO.length())));
		}
		return sb.toString();
	}
}
