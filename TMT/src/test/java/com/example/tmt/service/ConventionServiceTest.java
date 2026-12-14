package com.example.tmt.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

import com.example.tmt.dto.ConventionRequest;
import com.example.tmt.dto.ConventionResponse;
import com.example.tmt.dto.PageResponse;
import com.example.tmt.model.Client;
import com.example.tmt.model.Convention;
import com.example.tmt.model.Formation;
import com.example.tmt.repository.ClientRepository;
import com.example.tmt.repository.ConventionRepository;
import com.example.tmt.repository.FormationRepository;

@ExtendWith(MockitoExtension.class)
class ConventionServiceTest {

	@Mock private ConventionRepository conventionRepository;
	@Mock private ClientRepository clientRepository;
	@Mock private FormationRepository formationRepository;

	@InjectMocks
	private ConventionService conventionService;

	// ---- getConventions ----

	@Test
	void getConventions_returnsAll() {
		when(conventionRepository.findAll(any(Pageable.class)))
			.thenReturn(new PageImpl<>(List.of(buildConvention(1L), buildConvention(2L))));

		PageResponse<ConventionResponse> result = conventionService.getConventions(PageRequest.of(0, 10));

		assertThat(result.content()).hasSize(2);
	}

	// ---- getConvention ----

	@Test
	void getConvention_returnsResponse_whenFound() {
		when(conventionRepository.findById(1L)).thenReturn(Optional.of(buildConvention(1L)));

		ConventionResponse response = conventionService.getConvention(1L);

		assertThat(response.id()).isEqualTo(1L);
	}

	@Test
	void getConvention_throws404_whenNotFound() {
		when(conventionRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> conventionService.getConvention(99L))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	// ---- createConvention ----

	@Test
	void createConvention_savesAndReturnsResponse() {
		when(clientRepository.findById(1L)).thenReturn(Optional.of(new Client()));
		when(formationRepository.findById(1L)).thenReturn(Optional.of(new Formation()));
		when(conventionRepository.save(any(Convention.class))).thenAnswer(inv -> {
			Convention c = inv.getArgument(0);
			c.setId(1L);
			return c;
		});

		ConventionResponse response = conventionService.createConvention(buildRequest());

		assertThat(response.id()).isEqualTo(1L);
		assertThat(response.rythm()).isEqualTo("Weekly");
		verify(conventionRepository).save(any(Convention.class));
	}
	
	@Test
	void createConvention_throws400_whenClientNotFound() {
		ConventionRequest request = new ConventionRequest(99L, 1L, "Weekly", 10, 5);
	    when(clientRepository.findById(99L)).thenReturn(Optional.empty());

	    // WHEN + THEN : l'appel doit lever une exception 400
	    assertThatThrownBy(() -> conventionService.createConvention(request))
	        .isInstanceOf(ResponseStatusException.class)
	        .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
	            .isEqualTo(HttpStatus.BAD_REQUEST));

	    // Et rien n'a été sauvegardé
	    verify(conventionRepository, never()).save(any());	
	    }
	
	@Test
	void createConvention_throws400_whenFormationNotFound() {
		 // GIVEN : le client existe, la formation 99 n'existe pas
	    ConventionRequest request = new ConventionRequest(1L, 99L, "Weekly", 10, 5);
	    when(clientRepository.findById(1L)).thenReturn(Optional.of(new Client()));
	    when(formationRepository.findById(99L)).thenReturn(Optional.empty());

	    // WHEN + THEN : c'est bien la formation qui est en cause
	    assertThatThrownBy(() -> conventionService.createConvention(request))
	        .isInstanceOf(ResponseStatusException.class)
	        .hasMessageContaining("Formation introuvable")
	        .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
	            .isEqualTo(HttpStatus.BAD_REQUEST));

	    verify(conventionRepository, never()).save(any());
	}

	// ---- updateConvention ----

	@Test
	void updateConvention_updatesAndReturnsResponse() {
		Convention existing = buildConvention(1L);
		when(conventionRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(clientRepository.findById(1L)).thenReturn(Optional.of(new Client()));
		when(formationRepository.findById(1L)).thenReturn(Optional.of(new Formation()));
		when(conventionRepository.save(any(Convention.class))).thenReturn(existing);

		ConventionResponse response = conventionService.updateConvention(buildRequest(), 1L);

		assertThat(response.rythm()).isEqualTo("Weekly");
	}

	@Test
	void updateConvention_throws404_whenNotFound() {
		when(conventionRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> conventionService.updateConvention(buildRequest(), 99L))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	// ---- deleteConvention ----

	@Test
	void deleteConvention_deletesSuccessfully() {
		Convention convention = buildConvention(1L);
		when(conventionRepository.findById(1L)).thenReturn(Optional.of(convention));

		conventionService.deleteConvention(1L);

		verify(conventionRepository).delete(convention);
	}

	@Test
	void deleteConvention_throws404_whenNotFound() {
		when(conventionRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> conventionService.deleteConvention(99L))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	// ---- Helpers ----

	private Convention buildConvention(Long id) {
		Convention c = new Convention();
		c.setId(id);
		c.setRythm("Weekly");
		c.setNbParticipants(10);
		c.setNbSeances(5);
		return c;
	}

	private ConventionRequest buildRequest() {
		return new ConventionRequest(1L, 1L, "Weekly", 10, 5);
	}
}
