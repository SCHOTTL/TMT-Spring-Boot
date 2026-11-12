package com.example.tmt.dto;

import com.example.tmt.model.Client;

public record ClientResponse(Long id,
		String name,
		String type,
		String sirenSiret,
		String representative,
		String job,
		String email,
		String phone,
		String address,
		String postalCode,
		String city) {
	public static ClientResponse from(Client client) {
		return new ClientResponse(
			client.getId(),
			client.getName(),
			client.getType(),
			client.getSirenSiret(),
			client.getRepresentative(),
			client.getJob(),
			client.getEmail(),
			client.getPhone(),
			client.getAddress(),
			client.getPostalCode(),
			client.getCity()
		);
	}
}
