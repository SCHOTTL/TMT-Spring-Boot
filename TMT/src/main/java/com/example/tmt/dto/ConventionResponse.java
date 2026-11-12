package com.example.tmt.dto;

import java.util.Comparator;
import java.util.List;

import com.example.tmt.model.Convention;

public record ConventionResponse(
		Long id,
		ClientSummary client,
		FormationSummary formation,
		String rythm,
		Integer nbParticipants,
		Integer nbSeances,
		List<ParticipantSummary> participants
	) {
		public static ConventionResponse from(Convention convention) {
			return new ConventionResponse(
				convention.getId(),
				ClientSummary.from(convention.getClient()),
				FormationSummary.from(convention.getFormation()),
				convention.getRythm(),
				convention.getNbParticipants(),
				convention.getNbSeances(),
				convention.getParticipants().stream()
					.map(ParticipantSummary::from)
					.sorted(Comparator.comparing(ParticipantSummary::id)) // un Set n'a pas d'ordre : on trie pour un JSON stable
					.toList()
			);
		}
	}
