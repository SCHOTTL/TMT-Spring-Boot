package com.example.tmt.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.tmt.dto.CreateUserRequest;
import com.example.tmt.dto.UpdateRoleRequest;
import com.example.tmt.dto.UserResponse;
import com.example.tmt.model.Role;
import com.example.tmt.model.User;
import com.example.tmt.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Transactional(readOnly = true)
	public List<UserResponse> getUsers() {
		return userRepository.findAll().stream()
			.map(UserResponse::from)
			.toList();
	}

	@Transactional(readOnly = true)
	public UserResponse getUser(Long id) {
		return UserResponse.from(findUserOrThrow(id));
	}

	/** Utilisé par GET /api/me : l'email vient du token (claim "sub"). */
	@Transactional(readOnly = true)
	public UserResponse getUserByEmail(String email) {
		return userRepository.findByEmail(email)
			.map(UserResponse::from)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
	}

	@Transactional
	public UserResponse createUser(CreateUserRequest request) {
		if (request.role() == Role.SUPER_ADMIN) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Impossible de créer un super administrateur");
		}
		if (userRepository.existsByEmail(request.email())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Un utilisateur avec cet email existe déjà");
		}
		User user = new User();
		user.setEmail(request.email());
		user.setPassword(passwordEncoder.encode(request.password()));
		user.setRole(request.role());
		return UserResponse.from(userRepository.save(user));
	}

	/** Promouvoir (USER -> ADMIN) ou rétrograder (ADMIN -> USER). */
	@Transactional
	public UserResponse updateRole(Long id, UpdateRoleRequest request) {
		User user = findUserOrThrow(id);
		if (user.getRole() == Role.SUPER_ADMIN) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Le rôle d'un super administrateur ne peut pas être modifié");
		}
		if (request.role() == Role.SUPER_ADMIN) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Impossible de promouvoir un utilisateur super administrateur");
		}
		user.setRole(request.role());
		return UserResponse.from(userRepository.save(user));
	}

	private User findUserOrThrow(Long id) {
		return userRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
	}
	
}
