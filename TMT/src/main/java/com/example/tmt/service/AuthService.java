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
import com.example.tmt.security.AccountLockoutService;
import com.example.tmt.security.JwtService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
	private final AuthenticationManager authenticationManager;
	private final UserRepository userRepository;
	private final JwtService jwtService;
	private final AccountLockoutService accountLockoutService;

	@Transactional(readOnly = true)
	public LoginResponse login(LoginRequest request) {
		// A07 - Authentication Failures : vérification du verrouillage avant la tentative
		if (accountLockoutService.isLocked(request.email())) {
			log.warn("AUDIT - Compte verrouillé, tentative bloquée : email={}", request.email());
			throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
				"Trop de tentatives, réessayez dans 15 minutes");
		}

		try {
			authenticationManager.authenticate(
				UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));
		} catch (AuthenticationException e) {
			accountLockoutService.recordFailure(request.email());
			log.warn("AUDIT - Authentification échouée : email={}", request.email());
			// Même message que l'email existe ou non : on ne révèle pas quels comptes existent
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect");
		}

		accountLockoutService.resetFailures(request.email());
		log.info("AUDIT - Authentification réussie : email={}", request.email());

		User user = userRepository.findByEmail(request.email())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect"));
		return jwtService.generateToken(user);
	}
}
