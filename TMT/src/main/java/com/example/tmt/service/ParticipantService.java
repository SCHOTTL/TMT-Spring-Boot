package com.example.tmt.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.tmt.dto.PageResponse;
import com.example.tmt.dto.ParticipantRequest;
import com.example.tmt.dto.ParticipantResponse;
import com.example.tmt.model.Convention;
import com.example.tmt.model.Participant;
import com.example.tmt.repository.ConventionRepository;
import com.example.tmt.repository.ParticipantRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ParticipantService {
	private final ParticipantRepository participantrepository;
	private final ConventionRepository conventionRepository;
	
	@Transactional(readOnly=true)
	public PageResponse<ParticipantResponse> getParticipants(Pageable pageable){
		return PageResponse.from(participantrepository.findAll(pageable).map(ParticipantResponse::from));
		}
	
	@Transactional(readOnly=true)
	public ParticipantResponse getParticipant(Long id) {
		return ParticipantResponse.from(findParticipantOrThrow(id));
	}
	
	@Transactional
	public ParticipantResponse createParticipant(ParticipantRequest request) {
		if (participantrepository.existsByEmail(request.email())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Un participant avec cet email existe déjà");
		}
		Participant created=new Participant();
		request.applyTo(created);
		return ParticipantResponse.from(participantrepository.save(created));
	}
	
	@Transactional
	public ParticipantResponse updateParticipant(ParticipantRequest request, Long id) {
		Participant participant = findParticipantOrThrow(id);
		if (participantrepository.existsByEmailAndIdNot(request.email(), id)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Un participant avec cet email existe déjà");
		}
		request.applyTo(participant);
		participant.getConventions().clear();
		participant.getConventions().addAll(findConventionsOrThrow(request.conventionIds()));
		return ParticipantResponse.from(participantrepository.save(participant));
	}
	
	@Transactional
	public void deleteParticipant(Long id) {
		Participant participant = findParticipantOrThrow(id);
		participantrepository.delete(participant);
	}
	
	private Participant findParticipantOrThrow(Long id) {
		return participantrepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Participant introuvable"));
	}
	
	private Set<Convention> findConventionsOrThrow(Set<Long> ids) {
		if (ids == null || ids.isEmpty()) {
			return Set.of(); // aucune convention : c'est autorisé
		}
		List<Convention> conventions = conventionRepository.findAllById(ids);
		if (conventions.size() != ids.size()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Une ou plusieurs conventions sont introuvables");
		}
		return new HashSet<>(conventions);
	}
}
