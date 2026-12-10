package com.loyaltyaccess.service;

import com.loyaltyaccess.dto.CajeroRequest;
import com.loyaltyaccess.dto.CajeroResponse;
import com.loyaltyaccess.entity.Cajero;
import com.loyaltyaccess.negocio.NegocioService;
import com.loyaltyaccess.repository.CajeroRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Administración de cajeros por negocio. El cajero es opcional (diagrama de clases). */
@Service
public class CajeroService {

	private final CajeroRepository cajeros;
	private final NegocioService negocios;
	private final PasswordEncoder passwordEncoder;

	public CajeroService(CajeroRepository cajeros, NegocioService negocios, PasswordEncoder passwordEncoder) {
		this.cajeros = cajeros;
		this.negocios = negocios;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional
	public CajeroResponse crear(Long negocioId, CajeroRequest request) {
		negocios.obtenerEntidad(negocioId);
		String nombre = request == null || request.nombre() == null ? "" : request.nombre().trim();
		if (nombre.isEmpty() || nombre.length() > 80) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre del cajero es obligatorio");
		}
		String pin = request == null || request.pin() == null ? "" : request.pin();
		if (!pin.matches("\\d{4,6}")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El PIN debe tener de 4 a 6 dígitos");
		}
		Cajero cajero = new Cajero();
		cajero.setNombre(nombre);
		cajero.setNegocioId(negocioId);
		cajero.setPinHash(passwordEncoder.encode(pin));
		cajero.setActivo(true);
		return aRespuesta(cajeros.save(cajero));
	}

	@Transactional(readOnly = true)
	public List<CajeroResponse> listar(Long negocioId) {
		negocios.obtenerEntidad(negocioId);
		return cajeros.findByNegocioIdOrderByNombreAsc(negocioId).stream().map(this::aRespuesta).toList();
	}

	@Transactional
	public CajeroResponse cambiarEstado(Long negocioId, Long cajeroId, boolean activo) {
		Cajero cajero = cajeros.findByIdAndNegocioId(cajeroId, negocioId).orElseThrow(() ->
			new ResponseStatusException(HttpStatus.NOT_FOUND, "Cajero no encontrado en este negocio"));
		cajero.setActivo(activo);
		return aRespuesta(cajeros.save(cajero));
	}

	private CajeroResponse aRespuesta(Cajero c) {
		return new CajeroResponse(c.getId(), c.getNombre(), c.isActivo());
	}
}
