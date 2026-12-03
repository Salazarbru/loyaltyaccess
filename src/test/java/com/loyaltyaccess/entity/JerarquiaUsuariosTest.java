package com.loyaltyaccess.entity;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Modifier;
import org.junit.jupiter.api.Test;

/**
 * Verifica la jerarquía del diagrama de clases sin necesidad de base de datos.
 * Usuario -> Operador -> (Dueno, Cajero); Usuario -> AdminPlataforma.
 */
class JerarquiaUsuariosTest {

	@Test
	void usuarioEsAbstracta() {
		assertTrue(Modifier.isAbstract(Usuario.class.getModifiers()));
	}

	@Test
	void operadorHeredaDeUsuario() {
		assertTrue(Usuario.class.isAssignableFrom(Operador.class));
	}

	@Test
	void duenoYCajeroSonOperadores() {
		assertTrue(new Dueno() instanceof Operador);
		assertTrue(new Cajero() instanceof Operador);
	}

	@Test
	void adminPlataformaNoEsOperador() {
		Object admin = new AdminPlataforma();
		assertFalse(admin instanceof Operador);
		assertTrue(admin instanceof Usuario);
	}

	@Test
	void cajeroEmpiezaActivo() {
		assertTrue(new Cajero().isActivo());
	}
}
