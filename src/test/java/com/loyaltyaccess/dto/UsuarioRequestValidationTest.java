package com.loyaltyaccess.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import jakarta.validation.ConstraintViolation;
import org.junit.jupiter.api.Test;

class UsuarioRequestValidationTest {

	private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

	@Test
	void solicitudValidaPasa() {
		Set<ConstraintViolation<UsuarioRequest>> v =
				validator.validate(new UsuarioRequest("Ana", "ana@mail.com", "claveSegura1"));
		assertTrue(v.isEmpty());
	}

	@Test
	void claveCortaSeRechaza() {
		Set<ConstraintViolation<UsuarioRequest>> v =
				validator.validate(new UsuarioRequest("Ana", "ana@mail.com", "corta"));
		assertEquals(1, v.size());
	}

	@Test
	void correoInvalidoSeRechaza() {
		Set<ConstraintViolation<UsuarioRequest>> v =
				validator.validate(new UsuarioRequest("Ana", "no-es-correo", "claveSegura1"));
		assertEquals(1, v.size());
	}
}
