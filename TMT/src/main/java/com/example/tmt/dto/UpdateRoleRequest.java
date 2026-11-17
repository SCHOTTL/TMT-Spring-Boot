package com.example.tmt.dto;

import com.example.tmt.model.Role;

import jakarta.validation.constraints.NotNull;

public record UpdateRoleRequest(
		@NotNull(message = "Le rôle est obligatoire")
		Role role
		) {

}
