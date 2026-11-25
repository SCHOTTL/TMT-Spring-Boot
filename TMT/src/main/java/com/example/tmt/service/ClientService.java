package com.example.tmt.service;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.tmt.dto.ClientRequest;
import com.example.tmt.dto.ClientResponse;
import com.example.tmt.dto.PageResponse;
import com.example.tmt.model.Client;
import com.example.tmt.repository.ClientRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClientService {
	private final ClientRepository clientrepository;
	
	@Transactional(readOnly = true)
	public PageResponse<ClientResponse> getClients(Pageable pageable) {
		return PageResponse.from(clientrepository.findAll(pageable).map(ClientResponse::from));
	}
	
	@Transactional(readOnly=true)
	public  ClientResponse getClient(final Long id) {
		return ClientResponse.from(findClientOrThrow(id));
	}
	
	@Transactional
	public ClientResponse createClient(ClientRequest request) {
		if (clientrepository.existsByName(request.name())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Un client avec ce nom existe déjà");
		}
		if (clientrepository.existsByEmail(request.email())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Un client avec cet email existe déjà");
		}
		Client client = new Client();
		request.applyTo(client);
		return ClientResponse.from(clientrepository.save(client));
	}

	@Transactional
	public ClientResponse updateClient(Long id, ClientRequest request) {
		Client client = findClientOrThrow(id);
		if (clientrepository.existsByNameAndIdNot(request.name(), id)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Un client avec ce nom existe déjà");
		}
		if (clientrepository.existsByEmailAndIdNot(request.email(), id)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Un client avec cet email existe déjà");
		}
		request.applyTo(client);
		return ClientResponse.from(clientrepository.save(client));
	}

	@Transactional
	public void deleteClient(Long id) {
		Client client = findClientOrThrow(id);
		clientrepository.delete(client);
	}

	private Client findClientOrThrow(Long id) {
		return clientrepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable"));
	}
}
