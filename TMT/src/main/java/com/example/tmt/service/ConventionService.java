package com.example.tmt.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.tmt.dto.ConventionRequest;
import com.example.tmt.dto.ConventionResponse;
import com.example.tmt.model.Convention;
import com.example.tmt.repository.ConventionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ConventionService {
	private final ConventionRepository conventionrepository;
	
	@Transactional(readOnly=true)
	public List<ConventionResponse> getConventions(){
		return conventionrepository.findAll().stream().map(ConventionResponse::from).toList();
	}
	
	@Transactional(readOnly=true)
	public ConventionResponse getConvention(Long id) {
		return ConventionResponse.from(findConventionOrThrow(id));
	}
	
	@Transactional
	public ConventionResponse createConvention(ConventionRequest request) {
		Convention created = new Convention();
		request.applyTo(created);
		return ConventionResponse.from(conventionrepository.save(created));
	}
	
	@Transactional 
	public ConventionResponse updateConvention(ConventionRequest request, Long id) {
		Convention convention=findConventionOrThrow(id);
		request.applyTo(convention);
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
