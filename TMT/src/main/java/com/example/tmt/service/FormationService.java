package com.example.tmt.service;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.tmt.dto.FormationRequest;
import com.example.tmt.dto.FormationResponse;
import com.example.tmt.dto.PageResponse;
import com.example.tmt.model.Formateur;
import com.example.tmt.model.Formation;
import com.example.tmt.repository.FormateurRepository;
import com.example.tmt.repository.FormationRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FormationService {
	private final FormationRepository formationrepository;
	private final FormateurRepository formateurRepository;
	
	@Transactional(readOnly = true)
	public PageResponse<FormationResponse> getFormations(Pageable pageable){
		return PageResponse.from(formationrepository.findAll(pageable).map(FormationResponse::from));
	}
	
	@Transactional(readOnly = true)
	public FormationResponse getFormation(Long id) {
		return FormationResponse.from(findFormationOrThrow(id));
	}
	
	@Transactional
	public FormationResponse createFormation(FormationRequest request) {
		if (formationrepository.existsByName(request.name())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Une formation avec ce nom existe déjà");
		}
		Formation formation=new Formation();
		request.applyTo(formation);
		formation.setTrainer(findTrainerOrNull(request.trainerId()));
		return FormationResponse.from(formationrepository.save(formation));
	}
	
	@Transactional
	public FormationResponse updateFormation(Long id, FormationRequest request) {
		Formation formation = findFormationOrThrow(id);
		if (formationrepository.existsByNameAndIdNot(request.name(), id)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Une formation avec ce nom existe déjà");
		}
		request.applyTo(formation);
		formation.setTrainer(findTrainerOrNull(request.trainerId()));
		return FormationResponse.from(formationrepository.save(formation));
	}
	
	@Transactional
	public void deleteFormation(Long id) {
		Formation formation=findFormationOrThrow(id);
		formationrepository.delete(formation);
	}
	
	private Formation findFormationOrThrow(Long id) {
		return formationrepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Formation introuvable"));
	}
	
	private Formateur findTrainerOrNull(Long trainerId) {
		if (trainerId == null) {
			return null; // formateur facultatif
		}
		return formateurRepository.findById(trainerId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Formateur introuvable"));
	}
}
