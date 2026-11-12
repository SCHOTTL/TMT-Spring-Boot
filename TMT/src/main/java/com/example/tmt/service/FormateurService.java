package com.example.tmt.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.tmt.dto.ClientRequest;
import com.example.tmt.dto.ClientResponse;
import com.example.tmt.dto.FormateurRequest;
import com.example.tmt.dto.FormateurResponse;
import com.example.tmt.model.Formateur;
import com.example.tmt.repository.FormateurRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FormateurService {
	private final FormateurRepository formateurrepository;
	
	public List<FormateurResponse> getFormateurs(){
		return formateurrepository.findAll().stream().map(FormateurResponse::from).toList();
		}
	public FormateurResponse getFormateur( Long id) {
		return FormateurResponse.from(findFormateurOrThrow(id));
	}
	
	private Formateur findFormateurOrThrow(Long id) {
		return formateurrepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable"));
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
