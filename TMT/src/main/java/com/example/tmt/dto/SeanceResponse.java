package com.example.tmt.dto;

import java.time.LocalDate;

import com.example.tmt.model.Seance;

public record SeanceResponse(
		Long id,
		LocalDate date,
		ConventionSummary convention
		) {
	public static SeanceResponse from(Seance seance) {
		return new SeanceResponse(
			seance.getId(),
			seance.getDate(),
			ConventionSummary.from(seance.getConvention())
		);
	}
}
