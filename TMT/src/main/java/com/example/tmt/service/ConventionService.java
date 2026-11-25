package com.example.tmt.service;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.tmt.dto.ConventionRequest;
import com.example.tmt.dto.ConventionResponse;
import com.example.tmt.dto.PageResponse;
import com.example.tmt.model.Convention;
import com.example.tmt.repository.ClientRepository;
import com.example.tmt.repository.ConventionRepository;
import com.example.tmt.repository.FormationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ConventionService {
	private final ConventionRepository conventionrepository;
	private final ClientRepository clientrepository;
	private final FormationRepository formationrepository;

	
	@Transactional(readOnly = true)
	public PageResponse<ConventionResponse> getConventions(Pageable pageable) {
		return PageResponse.from(
			conventionrepository.findAll(pageable).map(ConventionResponse::from)
		);
	}
	
	@Transactional(readOnly=true)
	public ConventionResponse getConvention(Long id) {
		return ConventionResponse.from(findConventionOrThrow(id));
	}
	
	@Transactional
	public ConventionResponse createConvention(ConventionRequest request) {
		Convention created = new Convention();
		request.applyTo(created);
		created.setClient(clientrepository.findById(request.clientId())
			    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Client introuvable")));
			created.setFormation(formationrepository.findById(request.formationId())
			    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formation introuvable")));
		return ConventionResponse.from(conventionrepository.save(created));
	}
	
	@Transactional 
	public ConventionResponse updateConvention(ConventionRequest request, Long id) {
		Convention convention=findConventionOrThrow(id);
		request.applyTo(convention);
		convention.setClient(clientrepository.findById(request.clientId())
			    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Client introuvable")));
			convention.setFormation(formationrepository.findById(request.formationId())
			    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formation introuvable")));
		return ConventionResponse.from(conventionrepository.save(convention));
	}
	
	@Transactional
	public void deleteConvention(Long id) {
		Convention convention=findConventionOrThrow(id);
		conventionrepository.delete(convention);
	}
	
	private Convention findConventionOrThrow(Long id) {
		return conventionrepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Convention introuvable"));
	}
}
