package com.example.tmt.dto;

import java.time.LocalDate;

import com.example.tmt.model.Seance;

import jakarta.validation.constraints.NotNull;

public record SeanceRequest(
		@NotNull(message = "La date de la séance est obligatoire")
		LocalDate date,

		@NotNull(message = "La convention de la séance est obligatoire")
		Long conventionId
		) {
	public void applyTo(Seance seance) {
		seance.setDate(date);
	}
}
