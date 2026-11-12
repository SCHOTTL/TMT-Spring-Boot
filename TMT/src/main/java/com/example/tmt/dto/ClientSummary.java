package com.example.tmt.dto;

import com.example.tmt.model.Client;

public record ClientSummary(Long id, String name) {
	public static ClientSummary from(Client client) {
		if (client == null) {
			return null;
		}
		return new ClientSummary(client.getId(), client.getName());
	}
}
