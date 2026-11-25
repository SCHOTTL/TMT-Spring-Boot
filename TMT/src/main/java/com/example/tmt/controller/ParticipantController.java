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

import com.example.tmt.dto.PageResponse;
import com.example.tmt.dto.ParticipantRequest;
import com.example.tmt.dto.ParticipantResponse;
import com.example.tmt.service.ParticipantService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/participants")
public class ParticipantController {
	private final ParticipantService participantservice;
	
	@GetMapping
	public ResponseEntity<PageResponse<ParticipantResponse>> getParticipants(@ParameterObject @PageableDefault(size = 5, sort = "id") Pageable pageable){
		return ResponseEntity.ok(participantservice.getParticipants(pageable));
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<ParticipantResponse> getParticipant(@PathVariable Long id){
		return ResponseEntity.ok(participantservice.getParticipant(id));
	}
	
	@PostMapping
	public ResponseEntity<ParticipantResponse> createParticipant(@RequestBody @Valid ParticipantRequest request){
		ParticipantResponse created=participantservice.createParticipant(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<ParticipantResponse> updateParticipant(@RequestBody @Valid ParticipantRequest request, @PathVariable Long id){
		return ResponseEntity.ok(participantservice.updateParticipant(request, id));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteParticipant(@PathVariable Long id){
		participantservice.deleteParticipant(id);
		return ResponseEntity.noContent().build();
	}
}
