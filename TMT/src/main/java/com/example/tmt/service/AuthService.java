package com.example.tmt.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.tmt.dto.LoginRequest;
import com.example.tmt.dto.LoginResponse;
import com.example.tmt.model.User;
import com.example.tmt.repository.UserRepository;
import com.example.tmt.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
	private final AuthenticationManager authenticationManager;
	private final UserRepository userRepository;
	private final JwtService jwtService;

	@Transactional(readOnly = true)
	public LoginResponse login(LoginRequest request) {
		try {
			// Charge l'utilisateur (AppUserDetailsService) et compare le mot de passe au hash
			authenticationManager.authenticate(
				UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));
		} catch (AuthenticationException e) {
			// Même message que l'email existe ou non : on ne révèle pas quels comptes existent
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect");
		}

		User user = userRepository.findByEmail(request.email())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect"));
		return jwtService.generateToken(user);
	}
}
