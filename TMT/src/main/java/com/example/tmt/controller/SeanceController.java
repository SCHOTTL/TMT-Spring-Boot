package com.example.tmt.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.tmt.dto.SeanceRequest;
import com.example.tmt.dto.SeanceResponse;
import com.example.tmt.model.Convention;
import com.example.tmt.repository.ConventionRepository;
import com.example.tmt.repository.SeanceRepository;
import com.example.tmt.service.SeanceService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/seances")
public class SeanceController {
	private final SeanceService seanceservice;
	
	@GetMapping
	public ResponseEntity<List<SeanceResponse>> getSeances(){
		return ResponseEntity.ok(seanceservice.getSeances());
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<SeanceResponse> getSeance(@PathVariable Long id){
		return ResponseEntity.ok(seanceservice.getSeance(id));
	}
	
	@PostMapping
	public ResponseEntity<SeanceResponse> createSeance(@RequestBody @Valid SeanceRequest request){
		SeanceResponse created=seanceservice.createSeance(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<SeanceResponse> updateSeance(@RequestBody @Valid SeanceRequest request, @PathVariable Long id){
		return ResponseEntity.ok(seanceservice.updateSeance(request, id));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteSeance(@PathVariable Long id){
		seanceservice.deleteSeance(id);
		return ResponseEntity.noContent().build();
	}
}
