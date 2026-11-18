package com.example.tmt.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
		@NotBlank(message = "Le mail de l'utilisateur est obligatoire")
		@Email(message = "Le mail n'est pas valide")
		@Size(max = 180, message = "Le mail ne peut pas dépasser 180 caractères")
		String email,

		@NotBlank(message = "Le mot de passe est obligatoire")
		@Size(min = 8, max = 72, message = "Le mot de passe doit contenir entre 8 et 72 caractères")
		@Pattern(regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[^a-zA-Z0-9\\s]).+$",message = "Le mot de passe doit contenir au moins une majuscule, une minuscule, un chiffre et un caractère spécial")
		String password

		
	) {}
