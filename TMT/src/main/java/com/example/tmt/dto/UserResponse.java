package com.example.tmt.dto;

import java.time.Instant;

import com.example.tmt.model.Role;
import com.example.tmt.model.User;

public record UserResponse(
		Long id,
		String email,
		Role role,
		Instant createdAt,
		Instant updatedAt
		) {
	public static UserResponse from(User user) {
		return new UserResponse(
			user.getId(),
			user.getEmail(),
			user.getRole(),
			user.getCreatedAt(),
			user.getUpdatedAt()
		);
	}
}
