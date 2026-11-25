package com.example.tmt.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;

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

import com.example.tmt.dto.PageResponse;
import com.example.tmt.dto.ParticipantRequest;
import com.example.tmt.dto.ParticipantResponse;
import com.example.tmt.model.Client;
import com.example.tmt.model.Convention;
import com.example.tmt.model.Formation;
import com.example.tmt.model.Participant;
import com.example.tmt.repository.ConventionRepository;
import com.example.tmt.repository.ParticipantRepository;

@ExtendWith(MockitoExtension.class)
class ParticipantServiceTest {

	@Mock private ParticipantRepository participantRepository;
	@Mock private ConventionRepository conventionRepository;

	@InjectMocks
	private ParticipantService participantService;

	// ---- getParticipants ----

	@Test
	void getParticipants_returnsAll() {
		when(participantRepository.findAll(any(Pageable.class)))
			.thenReturn(new PageImpl<>(List.of(buildParticipant(1L, "a@test.com"), buildParticipant(2L, "b@test.com"))));

		PageResponse<ParticipantResponse> result = participantService.getParticipants(PageRequest.of(0, 10));

		assertThat(result.content()).hasSize(2);
	}

	// ---- getParticipant ----

	@Test
	void getParticipant_returnsResponse_whenFound() {
		when(participantRepository.findById(1L)).thenReturn(Optional.of(buildParticipant(1L, "a@test.com")));

		ParticipantResponse response = participantService.getParticipant(1L);

		assertThat(response.id()).isEqualTo(1L);
		assertThat(response.email()).isEqualTo("a@test.com");
	}

	@Test
	void getParticipant_throws404_whenNotFound() {
		when(participantRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> participantService.getParticipant(99L))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	// ---- createParticipant ----

	@Test
	void createParticipant_savesAndReturnsResponse() {
		when(participantRepository.existsByEmail("new@test.com")).thenReturn(false);
		when(participantRepository.save(any(Participant.class))).thenAnswer(inv -> {
			Participant p = inv.getArgument(0);
			p.setId(1L);
			return p;
		});

		ParticipantResponse response = participantService.createParticipant(
			new ParticipantRequest("Alice", "new@test.com", "Dev", null));

		assertThat(response.email()).isEqualTo("new@test.com");
		verify(participantRepository).save(any(Participant.class));
	}

	@Test
	void createParticipant_throws409_whenEmailAlreadyExists() {
		when(participantRepository.existsByEmail("taken@test.com")).thenReturn(true);

		assertThatThrownBy(() -> participantService.createParticipant(
			new ParticipantRequest("Alice", "taken@test.com", "Dev", null)))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.CONFLICT));
	}

	// ---- updateParticipant ----

	@Test
	void updateParticipant_updatesAndReturnsResponse_withoutConventions() {
		Participant existing = buildParticipant(1L, "old@test.com");
		when(participantRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(participantRepository.existsByEmailAndIdNot("new@test.com", 1L)).thenReturn(false);
		when(participantRepository.save(any(Participant.class))).thenReturn(existing);

		ParticipantResponse response = participantService.updateParticipant(
			new ParticipantRequest("Alice", "new@test.com", "Dev", null), 1L);

		assertThat(response.email()).isEqualTo("new@test.com");
	}

	@Test
	void updateParticipant_updatesAndReturnsResponse_withConventions() {
		Participant existing = buildParticipant(1L, "old@test.com");
		Convention convention = buildConvention(10L);
		when(participantRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(participantRepository.existsByEmailAndIdNot("new@test.com", 1L)).thenReturn(false);
		when(conventionRepository.findAllById(Set.of(10L))).thenReturn(List.of(convention));
		when(participantRepository.save(any(Participant.class))).thenReturn(existing);

		ParticipantResponse response = participantService.updateParticipant(
			new ParticipantRequest("Alice", "new@test.com", "Dev", Set.of(10L)), 1L);

		assertThat(response.email()).isEqualTo("new@test.com");
	}

	@Test
	void updateParticipant_throws404_whenNotFound() {
		when(participantRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> participantService.updateParticipant(
			new ParticipantRequest("Alice", "new@test.com", "Dev", null), 99L))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	@Test
	void updateParticipant_throws409_whenEmailTakenByOther() {
		when(participantRepository.findById(1L)).thenReturn(Optional.of(buildParticipant(1L, "old@test.com")));
		when(participantRepository.existsByEmailAndIdNot("taken@test.com", 1L)).thenReturn(true);

		assertThatThrownBy(() -> participantService.updateParticipant(
			new ParticipantRequest("Alice", "taken@test.com", "Dev", null), 1L))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.CONFLICT));
	}

	@Test
	void updateParticipant_throws404_whenConventionNotFound() {
		Participant existing = buildParticipant(1L, "old@test.com");
		when(participantRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(participantRepository.existsByEmailAndIdNot("new@test.com", 1L)).thenReturn(false);
		when(conventionRepository.findAllById(Set.of(99L))).thenReturn(List.of());

		assertThatThrownBy(() -> participantService.updateParticipant(
			new ParticipantRequest("Alice", "new@test.com", "Dev", Set.of(99L)), 1L))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	// ---- deleteParticipant ----

	@Test
	void deleteParticipant_deletesSuccessfully() {
		Participant participant = buildParticipant(1L, "a@test.com");
		when(participantRepository.findById(1L)).thenReturn(Optional.of(participant));

		participantService.deleteParticipant(1L);

		verify(participantRepository).delete(participant);
	}

	@Test
	void deleteParticipant_throws404_whenNotFound() {
		when(participantRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> participantService.deleteParticipant(99L))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	// ---- Helpers ----

	private Participant buildParticipant(Long id, String email) {
		Participant p = new Participant();
		p.setId(id);
		p.setName("Alice");
		p.setEmail(email);
		p.setJob("Dev");
		return p;
	}

	private Convention buildConvention(Long id) {
		Client client = new Client();
		client.setId(1L);
		client.setName("ACME");

		Formation formation = new Formation();
		formation.setId(1L);
		formation.setName("Java Basics");

		Convention c = new Convention();
		c.setId(id);
		c.setClient(client);
		c.setFormation(formation);
		c.setRythm("Weekly");
		c.setNbParticipants(10);
		c.setNbSeances(5);
		return c;
	}
}
