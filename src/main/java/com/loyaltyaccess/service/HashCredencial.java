package com.loyaltyaccess.service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/** PBKDF2 de prueba, sin guardar PIN ni contraseñas en texto plano. Sustituir por B05. */
public final class HashCredencial {
    private HashCredencial() {}
    private static final int ITERACIONES = 250000;
    public static String crear(char[] secreto) {
        byte[] salt = new byte[16]; new SecureRandom().nextBytes(salt);
        return "pbkdf2$" + ITERACIONES + "$" + Base64.getUrlEncoder().withoutPadding().encodeToString(salt)
            + "$" + Base64.getUrlEncoder().withoutPadding().encodeToString(derivar(secreto, salt, ITERACIONES));
    }
    public static boolean coincide(char[] secreto, String almacenado) {
        try {
            String[] p = almacenado.split("\\$", -1);
            if (p.length != 4 || !"pbkdf2".equals(p[0])) return false;
            int vueltas = Integer.parseInt(p[1]);
            if (vueltas < 100000 || vueltas > 1000000) return false;
            byte[] salt = Base64.getUrlDecoder().decode(p[2]);
            byte[] expected = Base64.getUrlDecoder().decode(p[3]);
            return salt.length >= 16 && expected.length == 32 &&
                MessageDigest.isEqual(expected, derivar(secreto, salt, vueltas));
        } catch (RuntimeException e) { return false; }
    }
    private static byte[] derivar(char[] secreto, byte[] salt, int vueltas) {
        var spec = new PBEKeySpec(secreto, salt, vueltas, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (Exception ex) { throw new IllegalStateException("PBKDF2 no disponible", ex); }
        finally { spec.clearPassword(); }
    }
}
