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

import com.example.tmt.dto.FormateurRequest;
import com.example.tmt.dto.FormateurResponse;
import com.example.tmt.dto.PageResponse;
import com.example.tmt.model.Formateur;
import com.example.tmt.repository.FormateurRepository;

@ExtendWith(MockitoExtension.class)
class FormateurServiceTest {

	@Mock private FormateurRepository formateurRepository;

	@InjectMocks
	private FormateurService formateurService;

	// ---- getFormateurs ----

	@Test
	void getFormateurs_returnsAll() {
		when(formateurRepository.findAll(any(Pageable.class)))
			.thenReturn(new PageImpl<>(List.of(buildFormateur(1L, "a@test.com"), buildFormateur(2L, "b@test.com"))));

		PageResponse<FormateurResponse> result = formateurService.getFormateurs(PageRequest.of(0, 10));

		assertThat(result.content()).hasSize(2);
	}

	// ---- getFormateur ----

	@Test
	void getFormateur_returnsResponse_whenFound() {
		when(formateurRepository.findById(1L)).thenReturn(Optional.of(buildFormateur(1L, "a@test.com")));

		FormateurResponse response = formateurService.getFormateur(1L);

		assertThat(response.id()).isEqualTo(1L);
		assertThat(response.email()).isEqualTo("a@test.com");
	}

	@Test
	void getFormateur_throws404_whenNotFound() {
		when(formateurRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> formateurService.getFormateur(99L))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	// ---- createFormateur ----

	@Test
	void createFormateur_savesAndReturnsResponse() {
		when(formateurRepository.existsByEmail("new@test.com")).thenReturn(false);
		when(formateurRepository.save(any(Formateur.class))).thenAnswer(inv -> {
			Formateur f = inv.getArgument(0);
			f.setId(1L);
			return f;
		});

		FormateurResponse response = formateurService.createFormateur(buildRequest("new@test.com"));

		assertThat(response.email()).isEqualTo("new@test.com");
		verify(formateurRepository).save(any(Formateur.class));
	}

	@Test
	void createFormateur_throws409_whenEmailAlreadyExists() {
		when(formateurRepository.existsByEmail("taken@test.com")).thenReturn(true);

		assertThatThrownBy(() -> formateurService.createFormateur(buildRequest("taken@test.com")))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.CONFLICT));
	}

	// ---- updateFormateur ----

	@Test
	void updateFormateur_updatesAndReturnsResponse() {
		Formateur existing = buildFormateur(1L, "old@test.com");
		when(formateurRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(formateurRepository.existsByEmailAndIdNot("new@test.com", 1L)).thenReturn(false);
		when(formateurRepository.save(any(Formateur.class))).thenReturn(existing);

		FormateurResponse response = formateurService.updateFormateur(1L, buildRequest("new@test.com"));

		assertThat(response.email()).isEqualTo("new@test.com");
	}

	@Test
	void updateFormateur_throws404_whenNotFound() {
		when(formateurRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> formateurService.updateFormateur(99L, buildRequest("new@test.com")))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	@Test
	void updateFormateur_throws409_whenEmailTakenByOther() {
		when(formateurRepository.findById(1L)).thenReturn(Optional.of(buildFormateur(1L, "old@test.com")));
		when(formateurRepository.existsByEmailAndIdNot("taken@test.com", 1L)).thenReturn(true);

		assertThatThrownBy(() -> formateurService.updateFormateur(1L, buildRequest("taken@test.com")))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.CONFLICT));
	}

	// ---- deleteFormateur ----

	@Test
	void deleteFormateur_deletesSuccessfully() {
		Formateur formateur = buildFormateur(1L, "a@test.com");
		when(formateurRepository.findById(1L)).thenReturn(Optional.of(formateur));

		formateurService.deleteFormateur(1L);

		verify(formateurRepository).delete(formateur);
	}

	@Test
	void deleteFormateur_throws404_whenNotFound() {
		when(formateurRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> formateurService.deleteFormateur(99L))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	// ---- Helpers ----

	private Formateur buildFormateur(Long id, String email) {
		Formateur f = new Formateur();
		f.setId(id);
		f.setFirstname("Jean");
		f.setLastname("Dupont");
		f.setEmail(email);
		f.setPhone("0600000000");
		f.setType("Independant");
		f.setSirenSiret("123456789");
		return f;
	}

	private FormateurRequest buildRequest(String email) {
		return new FormateurRequest("Jean", "Dupont", email, "0600000000", "Independant", "123456789");
	}
}
