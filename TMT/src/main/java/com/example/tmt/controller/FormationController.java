package com.example.tmt.controller;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.tmt.dto.FormationRequest;
import com.example.tmt.dto.FormationResponse;
import com.example.tmt.dto.PageResponse;
import com.example.tmt.service.FormationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/formations")
public class FormationController {
	public final FormationService formationservice;
	
	@GetMapping
	public ResponseEntity<PageResponse<FormationResponse>> getFormations(@ParameterObject @PageableDefault(size = 5, sort = "id") Pageable pageable){
		return ResponseEntity.ok(formationservice.getFormations(pageable));
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<FormationResponse> getFormation(@PathVariable Long id){
		return ResponseEntity.ok(formationservice.getFormation(id));
	}
	
	@PostMapping
	public ResponseEntity<FormationResponse> createFormation(@RequestBody @Valid FormationRequest request){
		FormationResponse created = formationservice.createFormation(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<FormationResponse> updateFormation(@PathVariable Long id, @RequestBody @Valid FormationRequest request) {
		return ResponseEntity.ok(formationservice.updateFormation(id, request));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteFormation(@PathVariable Long id){
		formationservice.deleteFormation(id);
		return ResponseEntity.noContent().build();
	}
}
