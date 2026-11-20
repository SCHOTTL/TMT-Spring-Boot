package com.example.tmt.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import com.example.tmt.config.SecurityConfig;
import com.example.tmt.dto.LoginRequest;
import com.example.tmt.dto.LoginResponse;
import com.example.tmt.dto.UserResponse;
import com.example.tmt.model.Role;
import com.example.tmt.service.AuthService;
import com.example.tmt.service.UserService;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
	"app.jwt.secret=c2VjcmV0a2V5Zm9yZGV2ZWxvcG1lbnRvbmx5ZG9ub3R1c2VpbnByb2R1Y3Rpb24=",
	"app.cors.allowed-origins=http://localhost:3000",
	"app.rate-limit.enabled=false"
})
class AuthControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean private AuthService authService;
	@MockitoBean private UserService userService;
	/** Requis par SecurityConfig.authenticationManager(). */
	@MockitoBean private UserDetailsService userDetailsService;

	// ---- POST /api/login ----

	@Test
	void login_returns200WithToken_onValidCredentials() throws Exception {
		when(authService.login(any(LoginRequest.class)))
			.thenReturn(new LoginResponse("my.jwt.token", "Bearer", Instant.now().plusSeconds(3600)));

		mockMvc.perform(post("/api/login")
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"user@test.com\",\"password\":\"Password1!\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.token").value("my.jwt.token"))
			.andExpect(jsonPath("$.tokenType").value("Bearer"));
	}

	@Test
	void login_returns401_onBadCredentials() throws Exception {
		when(authService.login(any(LoginRequest.class)))
			.thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect"));

		mockMvc.perform(post("/api/login")
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"user@test.com\",\"password\":\"wrong\"}"))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void login_returns400_whenEmailIsBlank() throws Exception {
		mockMvc.perform(post("/api/login")
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"\",\"password\":\"Password1!\"}"))
			.andExpect(status().isBadRequest());
	}

	@Test
	void login_returns400_whenBodyIsMissing() throws Exception {
		mockMvc.perform(post("/api/login")
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON))
			.andExpect(status().isBadRequest());
	}

	@Test
	void login_returns429_whenAccountIsLocked() throws Exception {
		when(authService.login(any(LoginRequest.class)))
			.thenThrow(new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Trop de tentatives"));

		mockMvc.perform(post("/api/login")
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"user@test.com\",\"password\":\"Password1!\"}"))
			.andExpect(status().isTooManyRequests());
	}

	// ---- GET /api/me ----

	@Test
	void me_returns200_whenAuthenticated() throws Exception {
		UserResponse fakeUser = new UserResponse(1L, "user@test.com", Role.USER, null, null);
		when(userService.getUserByEmail("user@test.com")).thenReturn(fakeUser);

		mockMvc.perform(get("/api/me")
				.with(jwt().jwt(builder -> builder.subject("user@test.com"))))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.email").value("user@test.com"));
	}

	@Test
	void me_returns401_whenNotAuthenticated() throws Exception {
		mockMvc.perform(get("/api/me"))
			.andExpect(status().isUnauthorized());
	}
}
