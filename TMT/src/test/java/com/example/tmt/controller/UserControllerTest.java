package com.example.tmt.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.example.tmt.config.SecurityConfig;
import com.example.tmt.dto.PageResponse;
import com.example.tmt.dto.UserResponse;
import com.example.tmt.model.Role;
import com.example.tmt.service.UserService;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
	"app.jwt.secret=c2VjcmV0a2V5Zm9yZGV2ZWxvcG1lbnRvbmx5ZG9ub3R1c2VpbnByb2R1Y3Rpb24=",
	"app.cors.allowed-origins=http://localhost:3000",
	"app.rate-limit.enabled=false"
})
class UserControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean private UserService userService;
	/** Requis par SecurityConfig.authenticationManager(). */
	@MockitoBean private UserDetailsService userDetailsService;

	// ---- Contrôle d'accès sur GET /api/users ----

	@Test
	void getUsers_returns401_whenNotAuthenticated() throws Exception {
		mockMvc.perform(get("/api/users"))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void getUsers_returns403_whenAuthenticatedAsUser() throws Exception {
		mockMvc.perform(get("/api/users")
				.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
			.andExpect(status().isForbidden());
	}

	@Test
	void getUsers_returns403_whenAuthenticatedAsAdmin() throws Exception {
		mockMvc.perform(get("/api/users")
				.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
			.andExpect(status().isForbidden());
	}

	@Test
	void getUsers_returns200_whenAuthenticatedAsSuperAdmin() throws Exception {
		when(userService.getUsers(any(Pageable.class)))
			.thenReturn(PageResponse.from(new PageImpl<>(List.of(
				new UserResponse(1L, "admin@test.com", Role.SUPER_ADMIN, null, null)))));

		mockMvc.perform(get("/api/users")
				.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_SUPER_ADMIN"))))
			.andExpect(status().isOk());
	}

	// ---- Contrôle d'accès sur DELETE /api/users/{id} ----

	@Test
	void deleteUser_returns403_whenAuthenticatedAsAdmin() throws Exception {
		mockMvc.perform(delete("/api/users/1")
				.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
			.andExpect(status().isForbidden());
	}

	// ---- Contrôle d'accès sur POST /api/users ----

	@Test
	void createUser_returns403_whenAuthenticatedAsUser() throws Exception {
		mockMvc.perform(post("/api/users")
				.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER")))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"new@test.com\",\"password\":\"Password1!\"}"))
			.andExpect(status().isForbidden());
	}

	@Test
	void createUser_returns201_whenAuthenticatedAsSuperAdmin() throws Exception {
		when(userService.createUser(org.mockito.ArgumentMatchers.any()))
			.thenReturn(new UserResponse(2L, "new@test.com", Role.USER, null, null));

		mockMvc.perform(post("/api/users")
				.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_SUPER_ADMIN")))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"new@test.com\",\"password\":\"Password1!\"}"))
			.andExpect(status().isCreated());
	}
}
