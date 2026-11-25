package com.example.tmt.service;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.tmt.dto.CreateUserRequest;
import com.example.tmt.dto.PageResponse;
import com.example.tmt.dto.UpdateRoleRequest;
import com.example.tmt.dto.UserResponse;
import com.example.tmt.model.Role;
import com.example.tmt.model.User;
import com.example.tmt.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Transactional(readOnly = true)
	public PageResponse<UserResponse> getUsers(Pageable pageable) {
		return PageResponse.from(userRepository.findAll(pageable).map(UserResponse::from));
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
		if (userRepository.existsByEmail(request.email())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Un utilisateur avec cet email existe déjà");
		}
		User user = new User();
		user.setEmail(request.email());
		user.setPassword(passwordEncoder.encode(request.password()));
		user.setRole(Role.USER);
		UserResponse response = UserResponse.from(userRepository.save(user));
		log.info("AUDIT - Compte créé : email={}", request.email());
		return response;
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
		Role previousRole = user.getRole();
		user.setRole(request.role());
		UserResponse response = UserResponse.from(userRepository.save(user));
		log.info("AUDIT - Rôle modifié : userId={}, {} -> {}", id, previousRole, request.role());
		return response;
	}

	@Transactional
	public void deleteUser(Long id, String currentUserEmail) {
		User user = findUserOrThrow(id);
		if (user.getRole() == Role.SUPER_ADMIN) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Un super administrateur ne peut pas être supprimé");
		}
		if (user.getEmail().equals(currentUserEmail)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Vous ne pouvez pas supprimer votre propre compte");
		}
		log.info("AUDIT - Compte supprimé : userId={}, email={}, par={}", id, user.getEmail(), currentUserEmail);
		userRepository.delete(user);
	}
	
	private User findUserOrThrow(Long id) {
		return userRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
	}
	
}
