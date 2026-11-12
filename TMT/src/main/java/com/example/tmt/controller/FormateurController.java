package com.example.tmt.controller;

import java.util.List;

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

import com.example.tmt.dto.FormateurRequest;
import com.example.tmt.dto.FormateurResponse;
import com.example.tmt.service.FormateurService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/formateurs")
@RequiredArgsConstructor
public class FormateurController {
	private final FormateurService formateurservice;
	
	@GetMapping
	public ResponseEntity<List<FormateurResponse>> getFormateurs(){
		return ResponseEntity.ok(formateurservice.getFormateurs());
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<FormateurResponse> getFormateur(@PathVariable Long id){
		return ResponseEntity.ok(formateurservice.getFormateur(id));
	}
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteFormateur(@PathVariable Long id){
		formateurservice.deleteFormateur(id);
		return ResponseEntity.noContent().build();
	}
	@PostMapping
	public ResponseEntity<FormateurResponse> createFormateur(@Valid @RequestBody FormateurRequest request){
		FormateurResponse created = formateurservice.createFormateur(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}
	@PutMapping("/{id}")
	public ResponseEntity<FormateurResponse> updateFormateur(@PathVariable Long id, @Valid @RequestBody FormateurRequest request){
		return ResponseEntity.ok(formateurservice.updateFormateur(id, request));
}
}
