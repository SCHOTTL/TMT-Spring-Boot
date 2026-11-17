package com.example.tmt.security;

import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.example.tmt.dto.LoginResponse;
import com.example.tmt.model.User;

@Service
public class JwtService {
	private final JwtEncoder jwtEncoder;
	private final long expirationMs;

	// Constructeur écrit à la main (pas @RequiredArgsConstructor) à cause du @Value
	public JwtService(JwtEncoder jwtEncoder, @Value("${app.jwt.expiration-ms}") long expirationMs) {
		this.jwtEncoder = jwtEncoder;
		this.expirationMs = expirationMs;
	}

	public LoginResponse generateToken(User user) {
		Instant now = Instant.now();
		Instant expiresAt = now.plusMillis(expirationMs);

		JwtClaimsSet claims = JwtClaimsSet.builder()
			.issuer("tmt-api")
			.issuedAt(now)
			.expiresAt(expiresAt)
			.subject(user.getEmail())                  // qui est connecté
			.claim("userId", user.getId())
			.claim("roles", List.of(user.getRole().name())) // lu par JwtAuthenticationConverter
			.build();

		// HS256 doit être précisé : par défaut l'encodeur attend une clé RSA (RS256)
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

		String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
		return new LoginResponse(token, "Bearer", expiresAt);
	}
}
