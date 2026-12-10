package com.loyaltyaccess.config;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class PasswordConfigTest {

	private final PasswordEncoder encoder = new PasswordConfig().passwordEncoder();

	@Test
	void elHashNoEsElTextoOriginal() {
		String hash = encoder.encode("claveSegura1");
		assertNotEquals("claveSegura1", hash);
		assertTrue(hash.startsWith("$2"), "debe ser BCrypt");
	}

	@Test
	void validaLaClaveOriginal() {
		String hash = encoder.encode("claveSegura1");
		assertTrue(encoder.matches("claveSegura1", hash));
		assertFalse(encoder.matches("otra", hash));
	}
}
