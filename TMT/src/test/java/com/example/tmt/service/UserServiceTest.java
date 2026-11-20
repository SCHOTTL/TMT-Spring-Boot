package com.example.tmt.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.example.tmt.dto.CreateUserRequest;
import com.example.tmt.dto.UpdateRoleRequest;
import com.example.tmt.dto.UserResponse;
import com.example.tmt.model.Role;
import com.example.tmt.model.User;
import com.example.tmt.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

	@Mock private UserRepository userRepository;
	@Mock private PasswordEncoder passwordEncoder;

	@InjectMocks
	private UserService userService;

	// ---- createUser ----

	@Test
	void createUser_savesUser_andReturnsResponse() {
		when(userRepository.existsByEmail("new@test.com")).thenReturn(false);
		when(passwordEncoder.encode(anyString())).thenReturn("hashed-pwd");
		when(userRepository.save(any(User.class))).thenAnswer(inv -> {
			User u = inv.getArgument(0);
			u.setId(1L);
			return u;
		});

		UserResponse response = userService.createUser(
			new CreateUserRequest("new@test.com", "Password1!"));

		assertThat(response.email()).isEqualTo("new@test.com");
		assertThat(response.role()).isEqualTo(Role.USER);
		verify(userRepository).save(any(User.class));
	}

	@Test
	void createUser_throws409_whenEmailAlreadyExists() {
		when(userRepository.existsByEmail("taken@test.com")).thenReturn(true);

		assertThatThrownBy(() -> userService.createUser(
			new CreateUserRequest("taken@test.com", "Password1!")))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.CONFLICT));
	}

	// ---- getUser ----

	@Test
	void getUser_returnsUserResponse_whenFound() {
		User user = buildUser(42L, "someone@test.com", Role.ADMIN);
		when(userRepository.findById(42L)).thenReturn(Optional.of(user));

		UserResponse response = userService.getUser(42L);

		assertThat(response.id()).isEqualTo(42L);
		assertThat(response.email()).isEqualTo("someone@test.com");
	}

	@Test
	void getUser_throws404_whenNotFound() {
		when(userRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> userService.getUser(99L))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.NOT_FOUND));
	}

	// ---- updateRole ----

	@Test
	void updateRole_updatesRole_andReturnsResponse() {
		User user = buildUser(1L, "user@test.com", Role.USER);
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));
		when(userRepository.save(any(User.class))).thenReturn(user);

		UserResponse response = userService.updateRole(1L, new UpdateRoleRequest(Role.ADMIN));

		assertThat(response.role()).isEqualTo(Role.ADMIN);
	}

	@Test
	void updateRole_throws403_whenTargetIsSuperAdmin() {
		User user = buildUser(1L, "super@test.com", Role.SUPER_ADMIN);
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));

		assertThatThrownBy(() -> userService.updateRole(1L, new UpdateRoleRequest(Role.ADMIN)))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.FORBIDDEN));
	}

	@Test
	void updateRole_throws400_whenPromotingToSuperAdmin() {
		User user = buildUser(1L, "user@test.com", Role.USER);
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));

		assertThatThrownBy(() -> userService.updateRole(1L, new UpdateRoleRequest(Role.SUPER_ADMIN)))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.BAD_REQUEST));
	}

	// ---- deleteUser ----

	@Test
	void deleteUser_deletesUser_successfully() {
		User user = buildUser(5L, "target@test.com", Role.USER);
		when(userRepository.findById(5L)).thenReturn(Optional.of(user));

		userService.deleteUser(5L, "admin@test.com");

		verify(userRepository).delete(user);
	}

	@Test
	void deleteUser_throws403_whenTargetIsSuperAdmin() {
		User user = buildUser(1L, "super@test.com", Role.SUPER_ADMIN);
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));

		assertThatThrownBy(() -> userService.deleteUser(1L, "admin@test.com"))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.FORBIDDEN));
	}

	@Test
	void deleteUser_throws403_whenDeletingOwnAccount() {
		User user = buildUser(3L, "admin@test.com", Role.ADMIN);
		when(userRepository.findById(3L)).thenReturn(Optional.of(user));

		assertThatThrownBy(() -> userService.deleteUser(3L, "admin@test.com"))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.FORBIDDEN));
	}

	// ---- Helpers ----

	private User buildUser(Long id, String email, Role role) {
		User user = new User();
		user.setId(id);
		user.setEmail(email);
		user.setRole(role);
		user.setPassword("hashed");
		return user;
	}
}
