package com.example.tmt.service;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.tmt.dto.PageResponse;
import com.example.tmt.dto.SeanceRequest;
import com.example.tmt.dto.SeanceResponse;
import com.example.tmt.model.Convention;
import com.example.tmt.model.Seance;
import com.example.tmt.repository.ConventionRepository;
import com.example.tmt.repository.SeanceRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SeanceService {
	
	private final SeanceRepository seancerepository;
	private final ConventionRepository conventionRepository;
	
	@Transactional(readOnly=true)
	public PageResponse<SeanceResponse> getSeances(Pageable pageable){
		return PageResponse.from(seancerepository.findAll(pageable).map(SeanceResponse::from));
	}
	
	@Transactional(readOnly=true)
	public SeanceResponse getSeance(Long id) {
		return SeanceResponse.from(findSeanceOrThrow(id));
	}
	
	@Transactional
	public SeanceResponse createSeance(SeanceRequest request) {
		Seance created=new Seance();
		request.applyTo(created);
		created.setConvention(findConventionOrThrow(request.conventionId()));
		return SeanceResponse.from(seancerepository.save(created));
	}
	
	@Transactional
	public SeanceResponse updateSeance(SeanceRequest request, Long id) {
		Seance seance = findSeanceOrThrow(id);
		request.applyTo(seance);
		seance.setConvention(findConventionOrThrow(request.conventionId()));
		return SeanceResponse.from(seancerepository.save(seance));
	}
	
	@Transactional
	public void deleteSeance(Long id) {
		Seance seance=findSeanceOrThrow(id);
		seancerepository.delete(seance);
	}
	
	
	private Convention findConventionOrThrow(Long conventionId) {
		return conventionRepository.findById(conventionId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Convention introuvable"));
	}
	
	private Seance findSeanceOrThrow(Long id) {
		return seancerepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Séance introuvable"));
	}
}
