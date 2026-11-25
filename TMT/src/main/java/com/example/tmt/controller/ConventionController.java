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

import com.example.tmt.dto.ConventionRequest;
import com.example.tmt.dto.ConventionResponse;
import com.example.tmt.dto.PageResponse;
import com.example.tmt.service.ConventionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/conventions")
public class ConventionController {
	private final ConventionService conventionservice;
	
	@GetMapping
	public ResponseEntity<PageResponse<ConventionResponse>> getConventions(
			@ParameterObject @PageableDefault(size = 5, sort = "id") Pageable pageable) {
		return ResponseEntity.ok(conventionservice.getConventions(pageable));
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<ConventionResponse> getConvention(@PathVariable Long id){
		return ResponseEntity.ok(conventionservice.getConvention(id));
	}
	
	@PostMapping
	public ResponseEntity<ConventionResponse> createConvention(@RequestBody @Valid ConventionRequest request){
		ConventionResponse convention=conventionservice.createConvention(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(convention);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<ConventionResponse> updateConvention(@RequestBody @Valid ConventionRequest request,@PathVariable Long id){
		return ResponseEntity.ok(conventionservice.updateConvention(request, id));
	}
	
	@DeleteMapping("/{id}") 
	public ResponseEntity<Void> deleteConvention(@PathVariable Long id){
		conventionservice.deleteConvention(id);
		return ResponseEntity.noContent().build();
	}
}
