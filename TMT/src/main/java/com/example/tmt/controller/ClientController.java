package com.example.tmt.controller;

import java.util.List;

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

import com.example.tmt.dto.ClientRequest;
import com.example.tmt.dto.ClientResponse;
import com.example.tmt.dto.PageResponse;
import com.example.tmt.service.ClientService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {
	
	
	private final ClientService clientService;

	@GetMapping
	public ResponseEntity<PageResponse<ClientResponse>> getClients(@ParameterObject @PageableDefault(size = 5, sort = "id") Pageable pageable) {
		return ResponseEntity.ok(clientService.getClients(pageable));
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<ClientResponse> getClient(@PathVariable final Long id){
		return ResponseEntity.ok(clientService.getClient(id));
	}
	
	@PostMapping
	public ResponseEntity<ClientResponse> createClient(@Valid @RequestBody ClientRequest request) {
		ClientResponse created = clientService.createClient(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}

	@PutMapping("/{id}")
	public ResponseEntity<ClientResponse> updateClient(@PathVariable Long id, @Valid @RequestBody ClientRequest request) {
		return ResponseEntity.ok(clientService.updateClient(id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
		clientService.deleteClient(id);
		return ResponseEntity.noContent().build();
	}
}
