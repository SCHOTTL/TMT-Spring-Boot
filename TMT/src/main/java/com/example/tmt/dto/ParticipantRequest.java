package com.example.tmt.dto;

import java.util.Set;

import com.example.tmt.model.Participant;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ParticipantRequest(
		@NotBlank(message = "Le nom du participant est obligatoire")
		@Size(min = 2, max = 255, message = "Le nom doit contenir entre 2 et 255 caractères")
		String name,

		@NotBlank(message = "Le mail du participant est obligatoire")
		@Email(message = "Le mail n'est pas valide")
		@Size(max = 255, message = "Le mail ne peut pas dépasser 255 caractères")
		String email,

		@NotBlank(message = "Le poste du participant est obligatoire")
		@Size(min = 2, max = 255, message = "Le poste doit contenir entre 2 et 255 caractères")
		String job,

		/**
		 * Ids des conventions auxquelles le participant est inscrit.
		 * Facultatif : null ou vide = aucune convention.
		 * Participant étant le côté propriétaire du ManyToMany, c'est ici
		 * (et pas dans ConventionRequest) que se gère l'inscription.
		 */
		Set<Long> conventionIds
		) {
	public void applyTo(Participant participant) {
		participant.setName(name);
		participant.setEmail(email);
		participant.setJob(job);
	}
}
