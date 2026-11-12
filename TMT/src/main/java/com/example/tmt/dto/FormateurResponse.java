package com.example.tmt.dto;

import com.example.tmt.model.Formateur;

public record FormateurResponse(
		Long id,
		String firstname,
		String lastname,
		String email,
		String phone,
		String type,
		String sirenSiret) {
	public static FormateurResponse from(Formateur formateur) {
		return new FormateurResponse(
				formateur.getId(),
				formateur.getFirstname(),
				formateur.getLastname(),
				formateur.getEmail(),
				formateur.getPhone(),
				formateur.getType(),
				formateur.getSirenSiret()
				);
	}
}
