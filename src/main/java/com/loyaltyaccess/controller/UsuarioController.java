package com.loyaltyaccess.controller;

import com.loyaltyaccess.dto.UsuarioRequest;
import com.loyaltyaccess.dto.UsuarioResponse;
import com.loyaltyaccess.entity.Dueno;
import com.loyaltyaccess.repository.DuenoRepository;
import com.loyaltyaccess.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Endpoint de prueba. Usuario es abstracta, así que la API crea un Dueno.
 * La clave se guarda como hash BCrypt y la respuesta no la incluye.
 * B31 unificará los errores de este endpoint.
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

	private final DuenoRepository duenoRepository;
	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;

	public UsuarioController(DuenoRepository duenoRepository,
			UsuarioRepository usuarioRepository,
			PasswordEncoder passwordEncoder) {
		this.duenoRepository = duenoRepository;
		this.usuarioRepository = usuarioRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public UsuarioResponse crear(@Valid @RequestBody UsuarioRequest solicitud) {
		if (usuarioRepository.existsByCorreo(solicitud.correo())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "el correo ya está registrado");
		}
		Dueno dueno = new Dueno();
		dueno.setNombre(solicitud.nombre());
		dueno.setCorreo(solicitud.correo());
		dueno.setClaveHash(passwordEncoder.encode(solicitud.clave()));
		Dueno guardado = duenoRepository.save(dueno);
		return new UsuarioResponse(guardado.getId(), guardado.getNombre(), guardado.getCorreo());
	}
}
