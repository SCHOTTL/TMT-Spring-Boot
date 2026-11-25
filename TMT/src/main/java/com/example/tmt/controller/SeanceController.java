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
import com.example.tmt.dto.SeanceRequest;
import com.example.tmt.dto.SeanceResponse;
import com.example.tmt.service.SeanceService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/seances")
public class SeanceController {
	private final SeanceService seanceservice;
	
	@GetMapping
	public ResponseEntity<PageResponse<SeanceResponse>> getSeances(@ParameterObject @PageableDefault(size = 5, sort = "id") Pageable pageable){
		return ResponseEntity.ok(seanceservice.getSeances(pageable));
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
