package com.example.tmt.dto;

import java.util.ArrayList;
import java.util.List;

import com.example.tmt.model.Formateur;
import com.example.tmt.model.Formation;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FormateurRequest(
		@NotBlank(message = "Le prénom du formateur est obligatoire")
		@Size(min = 2, max = 50, message = "Le prénom doit contenir entre 2 et 50 caractères")
		String firstname,

		@NotBlank(message = "Le nom du formateur est obligatoire")
		@Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
		String lastname,

		@NotBlank(message = "Le mail du formateur est obligatoire")
		@Email(message = "Le mail n'est pas valide")
		@Size(max = 50, message = "Le mail ne peut pas dépasser 50 caractères")
		String email,

		@NotBlank(message = "Le numéro de téléphone du formateur est obligatoire")
		@Size(min = 2, max = 50, message = "Le numéro de téléphone doit contenir entre 2 et 50 caractères")
		String phone,

		@NotBlank(message = "Le type du formateur est obligatoire")
		@Size(min = 2, max = 50, message = "Le type doit contenir entre 2 et 50 caractères")
		String type,

		@NotBlank(message = "Le SIREN/SIRET du formateur est obligatoire")
		@Size(min = 9, max = 14, message = "Le SIREN/SIRET doit contenir entre 9 et 14 caractères")
		String sirenSiret) {
	public void applyTo(Formateur formateur) {
		formateur.setFirstname(firstname);
		formateur.setLastname(lastname);
		formateur.setEmail(email);
		formateur.setPhone(phone);
		formateur.setType(type);
		formateur.setSirenSiret(sirenSiret);
	}
}
