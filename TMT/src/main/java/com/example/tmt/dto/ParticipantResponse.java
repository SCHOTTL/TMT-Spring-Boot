package com.example.tmt.dto;

import java.util.Comparator;
import java.util.List;

import com.example.tmt.model.Participant;

public record ParticipantResponse(
		Long id,
		String name,
		String email,
		String job,
		List<ConventionSummary> conventions
		) {
	public static ParticipantResponse from(Participant participant) {
		return new ParticipantResponse(
			participant.getId(),
			participant.getName(),
			participant.getEmail(),
			participant.getJob(),
			participant.getConventions().stream()
				.map(ConventionSummary::from)
				.sorted(Comparator.comparing(ConventionSummary::id)) // un Set n'a pas d'ordre : on trie pour un JSON stable
				.toList()
		);
	}
}
