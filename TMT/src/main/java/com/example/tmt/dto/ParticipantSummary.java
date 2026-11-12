package com.example.tmt.dto;

import com.example.tmt.model.Participant;

public record ParticipantSummary(Long id, String name, String email) {
	public static ParticipantSummary from(Participant participant) {
		if (participant == null) {
			return null;
		}
		return new ParticipantSummary(participant.getId(), participant.getName(), participant.getEmail());
	}
}
