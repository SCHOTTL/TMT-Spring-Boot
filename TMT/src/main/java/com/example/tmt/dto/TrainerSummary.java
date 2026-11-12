package com.example.tmt.dto;

import com.example.tmt.model.Formateur;

public record TrainerSummary(Long id, String firstname, String lastname) {
	public static TrainerSummary from(Formateur formateur) {
		if (formateur == null) {
			return null;
		}
		return new TrainerSummary(formateur.getId(), formateur.getFirstname(), formateur.getLastname());
	}
}