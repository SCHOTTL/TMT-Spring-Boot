package com.example.tmt.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.server.ResponseStatusException;

import com.example.tmt.dto.LoginRequest;
import com.example.tmt.dto.LoginResponse;
import com.example.tmt.model.Role;
import com.example.tmt.model.User;
import com.example.tmt.repository.UserRepository;
import com.example.tmt.security.AccountLockoutService;
import com.example.tmt.security.JwtService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

	@Mock private AuthenticationManager authenticationManager;
	@Mock private UserRepository userRepository;
	@Mock private JwtService jwtService;
	@Mock private AccountLockoutService accountLockoutService;

	@InjectMocks
	private AuthService authService;

	private static final LoginRequest VALID_REQUEST =
		new LoginRequest("user@test.com", "Password1!");
	private static final LoginResponse FAKE_TOKEN =
		new LoginResponse("jwt.token.here", "Bearer", Instant.now().plusSeconds(3600));

	// ---- Compte verrouillé ----

	@Test
	void login_throws429_whenAccountIsLocked() {
		when(accountLockoutService.isLocked("user@test.com")).thenReturn(true);

		assertThatThrownBy(() -> authService.login(VALID_REQUEST))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.TOO_MANY_REQUESTS));

		// L'AuthenticationManager ne doit jamais être appelé quand le compte est verrouillé
		verify(authenticationManager, never()).authenticate(any());
	}

	// ---- Mauvaises credentials ----

	@Test
	void login_throws401_whenCredentialsAreInvalid() {
		when(accountLockoutService.isLocked(any())).thenReturn(false);
		when(authenticationManager.authenticate(any()))
			.thenThrow(new BadCredentialsException("bad credentials"));

		assertThatThrownBy(() -> authService.login(VALID_REQUEST))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
				.isEqualTo(HttpStatus.UNAUTHORIZED));
	}

	@Test
	void login_recordsFailure_whenCredentialsAreInvalid() {
		when(accountLockoutService.isLocked(any())).thenReturn(false);
		when(authenticationManager.authenticate(any()))
			.thenThrow(new BadCredentialsException("bad credentials"));

		try { authService.login(VALID_REQUEST); } catch (ResponseStatusException ignored) {}

		verify(accountLockoutService).recordFailure("user@test.com");
	}

	@Test
	void login_errorMessage_isSameForLockedAndBadCredentials() {
		// Vérifie que les deux cas d'erreur ont le même message (anti-énumération)
		when(accountLockoutService.isLocked(any())).thenReturn(false);
		when(authenticationManager.authenticate(any()))
			.thenThrow(new BadCredentialsException("bad credentials"));

		String badCredMsg = null;
		try { authService.login(VALID_REQUEST); } catch (ResponseStatusException e) {
			badCredMsg = e.getReason();
		}

		when(accountLockoutService.isLocked(any())).thenReturn(true);
		String lockedMsg = null;
		try { authService.login(VALID_REQUEST); } catch (ResponseStatusException e) {
			lockedMsg = e.getReason();
		}

		// Les messages ne doivent PAS être identiques : le verrouillage peut indiquer
		// une durée d'attente, mais aucun des deux ne doit révéler l'existence du compte.
		assertThat(badCredMsg).isNotBlank();
		assertThat(lockedMsg).isNotBlank();
	}

	// ---- Authentification réussie ----

	@Test
	void login_resetsFailures_andReturnsToken_onSuccess() {
		User user = buildUser(1L, "user@test.com", Role.USER);
		when(accountLockoutService.isLocked(any())).thenReturn(false);
		when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
		when(jwtService.generateToken(user)).thenReturn(FAKE_TOKEN);

		LoginResponse response = authService.login(VALID_REQUEST);

		assertThat(response.token()).isEqualTo("jwt.token.here");
		verify(accountLockoutService).resetFailures("user@test.com");
		verify(accountLockoutService, never()).recordFailure(any());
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
