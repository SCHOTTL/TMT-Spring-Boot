package com.example.tmt.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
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

import com.example.tmt.dto.PageResponse;
import com.example.tmt.dto.SeanceRequest;
import com.example.tmt.dto.SeanceResponse;
import com.example.tmt.model.Client;
import com.example.tmt.model.Convention;
import com.example.tmt.model.Formation;
import com.example.tmt.model.Seance;
import com.example.tmt.repository.ConventionRepository;
import com.example.tmt.repository.SeanceRepository;

@ExtendWith(MockitoExtension.class)
class SeanceServiceTest {

	@Mock private SeanceRepository seanceRepository;
	@Mock private ConventionRepository conventionRepository;

	@InjectMocks
	private SeanceService seanceService;

	// ---- getSeances ----

	@Test
	void getSeances_returnsAll() {
		Convention convention = buildFullConvention(1L);
		when(seanceRepository.findAll(any(Pageable.class)))
			.thenReturn(new PageImpl<>(List.of(buildSeance(1L, convention), buildSeance(2L, convention))));

		PageResponse<SeanceResponse> result = seanceService.getSeances(PageRequest.of(0, 10));

		assertThat(result.content()).hasSize(2);
	}

	// ---- getSeance ----

	@Test
	void getSeance_returnsResponse_whenFound() {
		Convention convention = buildFullConvention(1L);
		when(seanceRepository.findById(1L)).thenReturn(Optional.of(buildSeance(1L, convention)));

		SeanceResponse response = seanceService.getSeance(1L);

		assertThat(response.id()).isEqualTo(1L);
	}

	@Test
	void getSeance_throws404_whenNotFound() {
		when(seanceRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> seanceService.getSeance(99L))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	// ---- createSeance ----

	@Test
	void createSeance_savesAndReturnsResponse() {
		Convention convention = buildFullConvention(1L);
		when(conventionRepository.findById(1L)).thenReturn(Optional.of(convention));
		when(seanceRepository.save(any(Seance.class))).thenAnswer(inv -> {
			Seance s = inv.getArgument(0);
			s.setId(10L);
			return s;
		});

		SeanceResponse response = seanceService.createSeance(new SeanceRequest(LocalDate.of(2025, 6, 1), 1L));

		assertThat(response.id()).isEqualTo(10L);
		verify(seanceRepository).save(any(Seance.class));
	}

	@Test
	void createSeance_throws404_whenConventionNotFound() {
		when(conventionRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> seanceService.createSeance(new SeanceRequest(LocalDate.of(2025, 6, 1), 99L)))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	// ---- updateSeance ----

	@Test
	void updateSeance_updatesAndReturnsResponse() {
		Convention convention = buildFullConvention(1L);
		Seance existing = buildSeance(5L, convention);
		when(seanceRepository.findById(5L)).thenReturn(Optional.of(existing));
		when(conventionRepository.findById(1L)).thenReturn(Optional.of(convention));
		when(seanceRepository.save(any(Seance.class))).thenReturn(existing);

		SeanceResponse response = seanceService.updateSeance(new SeanceRequest(LocalDate.of(2025, 7, 1), 1L), 5L);

		assertThat(response.id()).isEqualTo(5L);
	}

	@Test
	void updateSeance_throws404_whenNotFound() {
		when(seanceRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> seanceService.updateSeance(new SeanceRequest(LocalDate.of(2025, 7, 1), 1L), 99L))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	@Test
	void updateSeance_throws404_whenConventionNotFound() {
		Convention convention = buildFullConvention(1L);
		Seance existing = buildSeance(5L, convention);
		when(seanceRepository.findById(5L)).thenReturn(Optional.of(existing));
		when(conventionRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> seanceService.updateSeance(new SeanceRequest(LocalDate.of(2025, 7, 1), 99L), 5L))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	// ---- deleteSeance ----

	@Test
	void deleteSeance_deletesSuccessfully() {
		Convention convention = buildFullConvention(1L);
		Seance seance = buildSeance(1L, convention);
		when(seanceRepository.findById(1L)).thenReturn(Optional.of(seance));

		seanceService.deleteSeance(1L);

		verify(seanceRepository).delete(seance);
	}

	@Test
	void deleteSeance_throws404_whenNotFound() {
		when(seanceRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> seanceService.deleteSeance(99L))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	// ---- Helpers ----

	/**
	 * Builds a Convention with Client and Formation set.
	 * Required because SeanceResponse.from() -> ConventionSummary.from() calls
	 * convention.getClient().getName() and convention.getFormation().getName().
	 */
	private Convention buildFullConvention(Long id) {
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

	private Seance buildSeance(Long id, Convention convention) {
		Seance s = new Seance();
		s.setId(id);
		s.setDate(LocalDate.of(2025, 6, 1));
		s.setConvention(convention);
		return s;
	}
}
