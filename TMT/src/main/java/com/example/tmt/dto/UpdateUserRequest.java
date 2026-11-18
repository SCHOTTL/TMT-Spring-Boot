package com.example.tmt.dto;

import com.example.tmt.model.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
		@NotBlank(message = "Le mail de l'utilisateur est obligatoire")
		@Email(message = "Le mail n'est pas valide")
		@Size(max = 180, message = "Le mail ne peut pas dépasser 180 caractères")
		String email,

		@Size(min = 8, max = 72, message = "Le mot de passe doit contenir entre 8 et 72 caractères")
		@Pattern(
			regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z\\d\\s]).+$",
			message = "Le mot de passe doit contenir au moins une majuscule, une minuscule, un chiffre et un caractère spécial"
		)
		String password,

		@NotNull(message = "Le rôle est obligatoire")
		Role role
		) {
	
}
