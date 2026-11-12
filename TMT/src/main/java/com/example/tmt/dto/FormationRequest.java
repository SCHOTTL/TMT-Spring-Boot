package com.example.tmt.dto;

import com.example.tmt.model.Formateur;
import com.example.tmt.model.Formation;

import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record FormationRequest(
		@NotBlank(message= "Le nom de la formation est obligatoire")
		@Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
		String name,
		
		@NotBlank(message= "L'objectif général de la formation est obligatoire")
		@Size(min = 2, max=255 ,message = "L'objectif général doit contenir minimum 2 caractères")
		String globalObjective,
		
		@NotBlank(message= "L'objectif pédagogique de la formation est obligatoire")
		@Size(min = 2, message = "L'objectif pédagogique doit contenir minimum 2 caractères")
		String educationalObjective,
		
		@NotBlank(message= "Le programme de la formation est obligatoire")
		@Size(min = 2, message = "Le programme doit contenir minimum 2 caractères")
		String program,
		
		@NotNull(message= "La durée de la formation est obligatoire")
		@Positive(message="la valeur doit être obligatoirement positive")
		Integer duration,
		
		@NotBlank(message= "Les prérequis de la formation est obligatoire")
		@Size(min = 2, max=255,message = "Les prérequis doivent contenir minimum 2 caractères")
		String prerequisites,
		
		@NotNull(message= "Le nombre de participants à la formation est obligatoire")
		@Positive(message="la valeur doit être obligatoirement positive")
		Integer participants,
		
		
		Long trainerId,
		
		@NotNull(message= "Le statut la formation est obligatoire")
		Boolean status,
		
		@NotBlank(message= "Le public visé par la formation est obligatoire")
		@Size(min = 2, max = 255, message = "Le public visé doit contenir entre 2 et 255 caractères")
		String publicVise,
		
		@NotBlank(message= "Le rythme de la formation est obligatoire")
		@Size(min = 2, max = 255, message = "Le rythme doit contenir entre 2 et 255 caractères")
		String rythm,
		
		@NotBlank(message= "Le lieu de la formation est obligatoire")
		@Size(min = 2, max = 255, message = "Le lieu doit contenir entre 2 et 255 caractères")
		String place,
		
		@NotNull(message= "Le prix de la formation est obligatoire")
		@Positive(message="la valeur doit être obligatoirement supérieur à 0")
		Integer price,
		
		@NotBlank(message= "Les horaires de la formation sont obligatoires")
		@Size(min = 2, max = 255, message = "Les horaires doivent contenir entre 2 et 255 caractères")
		String horaires,
		
		@NotNull(message= "Le nombre minimum de participants à la formation est obligatoire")
		@Positive(message="la valeur doit être obligatoirement positive")
		Integer minParticipants,
		
		@NotBlank(message= "Le contact de la formation est obligatoire")
		@Size(min = 2, max = 255, message = "Le contact doit contenir entre 2 et 255 caractères")
		String contact
		) {
	public void applyTo(Formation formation) {
		formation.setName(name);
		formation.setGlobalObjective(globalObjective);
		formation.setEducationalObjective(educationalObjective);
		formation.setProgram(program);
		formation.setDuration(duration);
		formation.setPrerequisites(prerequisites);
		formation.setParticipants(participants);
		formation.setStatus(status);
		formation.setPublicVise(publicVise);
		formation.setRythm(rythm);
		formation.setPlace(place);
		formation.setPrice(price);
		formation.setHoraires(horaires);
		formation.setMinParticipants(minParticipants);
		formation.setContact(contact);
	}
}
