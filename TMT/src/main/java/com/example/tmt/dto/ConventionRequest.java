package com.example.tmt.dto;

import com.example.tmt.model.Convention;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ConventionRequest(
		@NotNull(message = "Le client de la convention est obligatoire")
		Long clientId,

		@NotNull(message = "La formation de la convention est obligatoire")
		Long formationId,

		@NotBlank(message = "Le rythme de la convention est obligatoire")
		@Size(min = 2, max = 255, message = "Le rythme doit contenir entre 2 et 255 caractères")
		String rythm,

		@NotNull(message = "Le nombre de participants est obligatoire")
		@Positive(message = "Le nombre de participants doit être supérieur à 0")
		Integer nbParticipants,

		@NotNull(message = "Le nombre de séances est obligatoire")
		@Positive(message = "Le nombre de séances doit être supérieur à 0")
		Integer nbSeances
		) {
	public void applyTo(Convention convention) {
		convention.setRythm(rythm);
		convention.setNbParticipants(nbParticipants);
		convention.setNbSeances(nbSeances);
	}
}
