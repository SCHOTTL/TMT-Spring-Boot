package com.example.tmt.dto;

import com.example.tmt.model.Formation;

public record FormationSummary(Long id, String name) {
	public static FormationSummary from(Formation formation) {
		if (formation == null) {
			return null;
		}
		return new FormationSummary(formation.getId(), formation.getName());
	}
}
