package com.example.tmt.service;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.tmt.dto.FormateurRequest;
import com.example.tmt.dto.FormateurResponse;
import com.example.tmt.dto.PageResponse;
import com.example.tmt.model.Formateur;
import com.example.tmt.repository.FormateurRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FormateurService {
	private final FormateurRepository formateurrepository;
	
	@Transactional(readOnly=true)
	public PageResponse<FormateurResponse> getFormateurs(Pageable pageable){
		return PageResponse.from(formateurrepository.findAll(pageable).map(FormateurResponse::from));
		}
	
	@Transactional(readOnly=true)
	public FormateurResponse getFormateur( Long id) {
		return FormateurResponse.from(findFormateurOrThrow(id));
	}
	
	
	private Formateur findFormateurOrThrow(Long id) {
		return formateurrepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Formateur introuvable"));
	}
	
	@Transactional
	public FormateurResponse createFormateur(FormateurRequest request) {
		if (formateurrepository.existsByEmail(request.email())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Un formateur avec cet email existe déjà");
		}
		Formateur formateur = new Formateur();
		request.applyTo(formateur);
		return FormateurResponse.from(formateurrepository.save(formateur));
	}
	
	@Transactional
	public FormateurResponse updateFormateur(Long id, FormateurRequest request) {
		Formateur formateur = findFormateurOrThrow(id);
		if (formateurrepository.existsByEmailAndIdNot(request.email(), id)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Un formateur avec cet email existe déjà");
		}
		request.applyTo(formateur);
		return FormateurResponse.from(formateurrepository.save(formateur));
	}

	@Transactional
	public void deleteFormateur(Long id) {
		Formateur formateur = findFormateurOrThrow(id);
		formateurrepository.delete(formateur);
	}
}
