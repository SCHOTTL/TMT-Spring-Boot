package com.example.tmt.dto;

import com.example.tmt.model.Convention;

public record ConventionSummary(Long id, String clientName, String formationName) {
	public static ConventionSummary from(Convention convention) {
		if (convention == null) {
			return null;
		}
		return new ConventionSummary(
			convention.getId(),
			convention.getClient().getName(),
			convention.getFormation().getName()
		);
	}
}
