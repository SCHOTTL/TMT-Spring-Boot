package com.example.tmt.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.tmt.dto.ClientRequest;
import com.example.tmt.dto.ClientResponse;
import com.example.tmt.dto.PageResponse;
import com.example.tmt.model.Client;
import com.example.tmt.repository.ClientRepository;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

	@Mock private ClientRepository clientRepository;

	@InjectMocks
	private ClientService clientService;

	// ---- getClients ----

	@Test
	void getClients_returnsAllClients() {
		when(clientRepository.findAll(any(Pageable.class)))
			.thenReturn(new PageImpl<>(List.of(buildClient(1L, "ACME"), buildClient(2L, "BETA"))));

		PageResponse<ClientResponse> result = clientService.getClients(PageRequest.of(0, 10));

		assertThat(result.content()).hasSize(2);
	}

	// ---- getClient ----

	@Test
	void getClient_returnsClientResponse_whenFound() {
		when(clientRepository.findById(1L)).thenReturn(Optional.of(buildClient(1L, "ACME")));

		ClientResponse response = clientService.getClient(1L);

		assertThat(response.id()).isEqualTo(1L);
		assertThat(response.name()).isEqualTo("ACME");
	}

	@Test
	void getClient_throws404_whenNotFound() {
		when(clientRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> clientService.getClient(99L))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	// ---- createClient ----

	@Test
	void createClient_savesAndReturnsResponse() {
		when(clientRepository.existsByName("ACME")).thenReturn(false);
		when(clientRepository.existsByEmail("acme@test.com")).thenReturn(false);
		when(clientRepository.save(any(Client.class))).thenAnswer(inv -> {
			Client c = inv.getArgument(0);
			c.setId(1L);
			return c;
		});

		ClientResponse response = clientService.createClient(buildRequest("ACME", "acme@test.com"));

		assertThat(response.name()).isEqualTo("ACME");
		assertThat(response.email()).isEqualTo("acme@test.com");
		verify(clientRepository).save(any(Client.class));
	}

	@Test
	void createClient_throws409_whenNameAlreadyExists() {
		when(clientRepository.existsByName("ACME")).thenReturn(true);

		assertThatThrownBy(() -> clientService.createClient(buildRequest("ACME", "acme@test.com")))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.CONFLICT));
	}

	@Test
	void createClient_throws409_whenEmailAlreadyExists() {
		when(clientRepository.existsByName("ACME")).thenReturn(false);
		when(clientRepository.existsByEmail("acme@test.com")).thenReturn(true);

		assertThatThrownBy(() -> clientService.createClient(buildRequest("ACME", "acme@test.com")))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.CONFLICT));
	}

	// ---- updateClient ----

	@Test
	void updateClient_updatesAndReturnsResponse() {
		Client existing = buildClient(1L, "OLD");
		when(clientRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(clientRepository.existsByNameAndIdNot("NEW", 1L)).thenReturn(false);
		when(clientRepository.existsByEmailAndIdNot("new@test.com", 1L)).thenReturn(false);
		when(clientRepository.save(any(Client.class))).thenReturn(existing);

		ClientResponse response = clientService.updateClient(1L, buildRequest("NEW", "new@test.com"));

		assertThat(response.name()).isEqualTo("NEW");
	}

	@Test
	void updateClient_throws404_whenNotFound() {
		when(clientRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> clientService.updateClient(99L, buildRequest("NEW", "new@test.com")))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	@Test
	void updateClient_throws409_whenNameTakenByOther() {
		when(clientRepository.findById(1L)).thenReturn(Optional.of(buildClient(1L, "OLD")));
		when(clientRepository.existsByNameAndIdNot("TAKEN", 1L)).thenReturn(true);

		assertThatThrownBy(() -> clientService.updateClient(1L, buildRequest("TAKEN", "new@test.com")))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.CONFLICT));
	}

	@Test
	void updateClient_throws409_whenEmailTakenByOther() {
		when(clientRepository.findById(1L)).thenReturn(Optional.of(buildClient(1L, "OLD")));
		when(clientRepository.existsByNameAndIdNot("NEW", 1L)).thenReturn(false);
		when(clientRepository.existsByEmailAndIdNot("taken@test.com", 1L)).thenReturn(true);

		assertThatThrownBy(() -> clientService.updateClient(1L, buildRequest("NEW", "taken@test.com")))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.CONFLICT));
	}

	// ---- deleteClient ----

	@Test
	void deleteClient_deletesSuccessfully() {
		Client client = buildClient(1L, "ACME");
		when(clientRepository.findById(1L)).thenReturn(Optional.of(client));

		clientService.deleteClient(1L);

		verify(clientRepository).delete(client);
	}

	@Test
	void deleteClient_throws404_whenNotFound() {
		when(clientRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> clientService.deleteClient(99L))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	// ---- Helpers ----

	private Client buildClient(Long id, String name) {
		Client c = new Client();
		c.setId(id);
		c.setName(name);
		c.setType("SA");
		c.setSirenSiret("123456789");
		c.setRepresentative("John Doe");
		c.setJob("CEO");
		c.setEmail(name.toLowerCase() + "@test.com");
		c.setPhone("0600000000");
		c.setAddress("1 rue Test");
		c.setPostalCode("75001");
		c.setCity("Paris");
		return c;
	}

	private ClientRequest buildRequest(String name, String email) {
		return new ClientRequest(name, "SA", "123456789", "John Doe", "CEO",
			email, "0600000000", "1 rue Test", "75001", "Paris");
	}
}
