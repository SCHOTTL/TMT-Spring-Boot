package com.example.tmt.dto;

import com.example.tmt.model.Formation;

public record FormationResponse(
		Long id,
		String name,
		String globalObjective,
		String educationalObjective,
		String program,
		Integer duration,
		String prerequisites,
		Integer participants,
		TrainerSummary trainer,
		Boolean status,
		String publicVise,
		String rythm,
		String place,
		Integer price,
		String horaires,
		Integer minParticipants,
		String contact
		) {
	public static FormationResponse from(Formation formation) {
		return new FormationResponse(
				formation.getId(),
				formation.getName(),
				formation.getGlobalObjective(),
				formation.getEducationalObjective(),
				formation.getProgram(),
				formation.getDuration(),
				formation.getPrerequisites(),
				formation.getParticipants(),
				TrainerSummary.from(formation.getTrainer()),
				formation.getStatus(),
				formation.getPublicVise(),
				formation.getRythm(),
				formation.getPlace(),
				formation.getPrice(),
				formation.getHoraires(),
				formation.getMinParticipants(),
				formation.getContact());
	}
}
