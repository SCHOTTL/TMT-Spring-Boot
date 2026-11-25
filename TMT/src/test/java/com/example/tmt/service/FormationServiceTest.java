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

import com.example.tmt.dto.FormationRequest;
import com.example.tmt.dto.FormationResponse;
import com.example.tmt.dto.PageResponse;
import com.example.tmt.model.Formateur;
import com.example.tmt.model.Formation;
import com.example.tmt.repository.FormateurRepository;
import com.example.tmt.repository.FormationRepository;

@ExtendWith(MockitoExtension.class)
class FormationServiceTest {

	@Mock private FormationRepository formationRepository;
	@Mock private FormateurRepository formateurRepository;

	@InjectMocks
	private FormationService formationService;

	// ---- getFormations ----

	@Test
	void getFormations_returnsAll() {
		when(formationRepository.findAll(any(Pageable.class)))
			.thenReturn(new PageImpl<>(List.of(buildFormation(1L, "Java"), buildFormation(2L, "Spring"))));

		PageResponse<FormationResponse> result = formationService.getFormations(PageRequest.of(0, 10));

		assertThat(result.content()).hasSize(2);
	}

	// ---- getFormation ----

	@Test
	void getFormation_returnsResponse_whenFound() {
		when(formationRepository.findById(1L)).thenReturn(Optional.of(buildFormation(1L, "Java")));

		FormationResponse response = formationService.getFormation(1L);

		assertThat(response.id()).isEqualTo(1L);
		assertThat(response.name()).isEqualTo("Java");
	}

	@Test
	void getFormation_throws404_whenNotFound() {
		when(formationRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> formationService.getFormation(99L))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	// ---- createFormation ----

	@Test
	void createFormation_savesAndReturnsResponse_withoutTrainer() {
		when(formationRepository.existsByName("Java")).thenReturn(false);
		when(formationRepository.save(any(Formation.class))).thenAnswer(inv -> {
			Formation f = inv.getArgument(0);
			f.setId(1L);
			return f;
		});

		FormationResponse response = formationService.createFormation(buildRequest("Java", null));

		assertThat(response.name()).isEqualTo("Java");
		assertThat(response.trainer()).isNull();
		verify(formationRepository).save(any(Formation.class));
	}

	@Test
	void createFormation_savesAndReturnsResponse_withTrainer() {
		Formateur trainer = buildFormateur(10L);
		when(formationRepository.existsByName("Java")).thenReturn(false);
		when(formateurRepository.findById(10L)).thenReturn(Optional.of(trainer));
		when(formationRepository.save(any(Formation.class))).thenAnswer(inv -> {
			Formation f = inv.getArgument(0);
			f.setId(1L);
			return f;
		});

		FormationResponse response = formationService.createFormation(buildRequest("Java", 10L));

		assertThat(response.name()).isEqualTo("Java");
		assertThat(response.trainer()).isNotNull();
	}

	@Test
	void createFormation_throws409_whenNameAlreadyExists() {
		when(formationRepository.existsByName("Java")).thenReturn(true);

		assertThatThrownBy(() -> formationService.createFormation(buildRequest("Java", null)))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.CONFLICT));
	}

	@Test
	void createFormation_throws404_whenTrainerNotFound() {
		when(formationRepository.existsByName("Java")).thenReturn(false);
		when(formateurRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> formationService.createFormation(buildRequest("Java", 99L)))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	// ---- updateFormation ----

	@Test
	void updateFormation_updatesAndReturnsResponse() {
		Formation existing = buildFormation(1L, "OLD");
		when(formationRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(formationRepository.existsByNameAndIdNot("NEW", 1L)).thenReturn(false);
		when(formationRepository.save(any(Formation.class))).thenReturn(existing);

		FormationResponse response = formationService.updateFormation(1L, buildRequest("NEW", null));

		assertThat(response.name()).isEqualTo("NEW");
	}

	@Test
	void updateFormation_throws404_whenNotFound() {
		when(formationRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> formationService.updateFormation(99L, buildRequest("NEW", null)))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	@Test
	void updateFormation_throws409_whenNameTakenByOther() {
		when(formationRepository.findById(1L)).thenReturn(Optional.of(buildFormation(1L, "OLD")));
		when(formationRepository.existsByNameAndIdNot("TAKEN", 1L)).thenReturn(true);

		assertThatThrownBy(() -> formationService.updateFormation(1L, buildRequest("TAKEN", null)))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.CONFLICT));
	}

	// ---- deleteFormation ----

	@Test
	void deleteFormation_deletesSuccessfully() {
		Formation formation = buildFormation(1L, "Java");
		when(formationRepository.findById(1L)).thenReturn(Optional.of(formation));

		formationService.deleteFormation(1L);

		verify(formationRepository).delete(formation);
	}

	@Test
	void deleteFormation_throws404_whenNotFound() {
		when(formationRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> formationService.deleteFormation(99L))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	// ---- Helpers ----

	private Formation buildFormation(Long id, String name) {
		Formation f = new Formation();
		f.setId(id);
		f.setName(name);
		f.setGlobalObjective("Learn " + name);
		f.setEducationalObjective("Apply " + name);
		f.setProgram("Program");
		f.setDuration(20);
		f.setPrerequisites("None");
		f.setParticipants(10);
		f.setStatus(true);
		f.setPublicVise("Everyone");
		f.setRythm("Weekly");
		f.setPlace("Paris");
		f.setPrice(1000);
		f.setHoraires("9h-17h");
		f.setMinParticipants(3);
		f.setContact("contact@test.com");
		return f;
	}

	private Formateur buildFormateur(Long id) {
		Formateur f = new Formateur();
		f.setId(id);
		f.setFirstname("Jean");
		f.setLastname("Dupont");
		f.setEmail("jean@test.com");
		f.setPhone("0600000000");
		f.setType("Independant");
		f.setSirenSiret("123456789");
		return f;
	}

	private FormationRequest buildRequest(String name, Long trainerId) {
		return new FormationRequest(name, "Learn " + name, "Apply " + name, "Program",
			20, "None", 10, trainerId, true, "Everyone", "Weekly", "Paris",
			1000, "9h-17h", 3, "contact@test.com");
	}
}
