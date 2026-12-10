package com.loyaltyaccess;

import com.loyaltyaccess.service.AutenticacionProvisionalService;
import com.loyaltyaccess.service.HashCredencial;

/**
 * Inicia sesión de verdad en pruebas: administrador, dueño y cajero del negocio 1.
 * Las pruebas usan los mismos tokens que usaría la aplicación.
 */
public final class TokensDePrueba {

	public static final String SECRETO_ADMIN = "admin-secreto-123";
	public static final String SECRETO_DUENO = "dueno-secreto-123";
	public static final String SECRETO_CAJERO = "1234";

	private TokensDePrueba() {
	}

	public static AutenticacionProvisionalService auth() {
		return new AutenticacionProvisionalService(
			"1=" + HashCredencial.crear(SECRETO_CAJERO.toCharArray()),
			"1|dueno@x.com=" + HashCredencial.crear(SECRETO_DUENO.toCharArray()),
			HashCredencial.crear(SECRETO_ADMIN.toCharArray()),
			null, null);
	}

	public static String admin(AutenticacionProvisionalService a) {
		return a.entrar(0L, "ADMIN", null, SECRETO_ADMIN);
	}

	public static String dueno(AutenticacionProvisionalService a) {
		return a.entrar(1L, "DUENO", "dueno@x.com", SECRETO_DUENO);
	}

	public static String cajero(AutenticacionProvisionalService a) {
		return a.entrar(1L, "CAJERO", null, SECRETO_CAJERO);
	}
}
