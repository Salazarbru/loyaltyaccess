package com.loyaltyaccess.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos para crear un usuario. La clave llega en texto y se guarda solo como hash.
 */
public record UsuarioRequest(
		@NotBlank String nombre,
		@NotBlank @Email String correo,
		@NotBlank @Size(min = 8, message = "la clave debe tener al menos 8 caracteres") String clave) {
}
