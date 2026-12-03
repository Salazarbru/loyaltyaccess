package com.loyaltyaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.loyaltyaccess.config.PasswordConfig;
import com.loyaltyaccess.entity.Cajero;
import com.loyaltyaccess.repository.CajeroRepository;
import com.loyaltyaccess.service.AutenticacionProvisionalService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

/** Roles por sesión: el rol sale del token, no de un encabezado que cualquiera puede enviar. */
class AutenticacionRolesTest {

	private final PasswordEncoder encoder = new PasswordConfig().passwordEncoder();
	private final CajeroRepository cajeros = mock(CajeroRepository.class);

	@Test
	void adminDuenoYCajeroTienenSuRol() {
		AutenticacionProvisionalService a = TokensDePrueba.auth();
		assertEquals("ADMIN_PLATAFORMA", a.rolDe(TokensDePrueba.admin(a)));
		assertEquals("DUENO", a.rolDe(TokensDePrueba.dueno(a)));
		assertEquals("CAJERO", a.rolDe(TokensDePrueba.cajero(a)));
	}

	@Test
	void sinTokenOTokenInventadoNoHayRol() {
		AutenticacionProvisionalService a = TokensDePrueba.auth();
		assertNull(a.rolDe(null));
		assertNull(a.rolDe("token-inventado"));
		assertTrue(!a.esAdmin("token-inventado"));
	}

	@Test
	void claveDeAdminIncorrectaSeRechaza() {
		AutenticacionProvisionalService a = TokensDePrueba.auth();
		assertThrows(ResponseStatusException.class, () -> a.entrar(0L, "ADMIN", null, "otra-clave-123"));
	}

	@Test
	void cajeroEntraConPinGuardadoEnBaseDeDatos() {
		Cajero c = new Cajero();
		c.setNombre("Mia");
		c.setNegocioId(5L);
		c.setActivo(true);
		c.setPinHash(encoder.encode("4321"));
		when(cajeros.findByNegocioIdAndActivoTrue(5L)).thenReturn(List.of(c));

		AutenticacionProvisionalService a = new AutenticacionProvisionalService("", "",
			com.loyaltyaccess.service.HashCredencial.crear(TokensDePrueba.SECRETO_ADMIN.toCharArray()),
			cajeros, encoder);

		String token = a.entrar(5L, "CAJERO", null, "4321");
		assertEquals("CAJERO", a.rolDe(token));
		assertTrue(a.valida(5L, token));
		assertThrows(ResponseStatusException.class, () -> a.entrar(5L, "CAJERO", null, "0000"));
	}
}
