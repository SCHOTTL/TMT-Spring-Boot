package com.example.tmt.dto;

import com.example.tmt.model.Client;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClientRequest(@NotBlank(message = "Le nom du client est obligatoire")
@Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
String name,

@NotBlank(message = "Le type du client est obligatoire")
@Size(min = 2, max = 50, message = "Le type doit contenir entre 2 et 50 caractères")
String type,

@Size(min = 9, max = 14, message = "Le SIREN/SIRET doit contenir entre 9 et 14 caractères")
String sirenSiret,

@NotBlank(message = "Le représentant du client est obligatoire")
@Size(min = 2, max = 50, message = "Le représentant doit contenir entre 2 et 50 caractères")
String representative,

@NotBlank(message = "Le poste du client est obligatoire")
@Size(min = 2, max = 50, message = "Le poste doit contenir entre 2 et 50 caractères")
String job,

@NotBlank(message = "Le mail du client est obligatoire")
@Email(message = "Le mail n'est pas valide")
@Size(max = 50, message = "Le mail ne peut pas dépasser 50 caractères")
String email,

@NotBlank(message = "Le numéro de téléphone du client est obligatoire")
@Size(min = 2, max = 50, message = "Le numéro de téléphone doit contenir entre 2 et 50 caractères")
String phone,

@NotBlank(message = "L'adresse du client est obligatoire")
@Size(min = 2, max = 255, message = "L'adresse doit contenir entre 2 et 255 caractères")
String address,

@NotBlank(message = "Le code postal du client est obligatoire")
@Pattern(regexp = "\\d{5}", message = "Le code postal doit contenir 5 chiffres")
String postalCode,

@NotBlank(message = "La ville du client est obligatoire")
@Size(min = 2, max = 50, message = "La ville doit contenir entre 2 et 50 caractères")
String city) {
	public void applyTo(Client client) {
		client.setName(name);
		client.setType(type);
		client.setSirenSiret(sirenSiret);
		client.setRepresentative(representative);
		client.setJob(job);
		client.setEmail(email);
		client.setPhone(phone);
		client.setAddress(address);
		client.setPostalCode(postalCode);
		client.setCity(city);
	}
}
