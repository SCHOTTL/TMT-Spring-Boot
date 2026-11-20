package com.example.tmt.security;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A09 - Security Logging : injecte un identifiant de corrélation dans le MDC SLF4J
 * et dans le header de réponse {@code X-Request-ID}.
 * <p>
 * Si le client envoie un {@code X-Request-ID}, il est réutilisé.
 * Sinon un UUID est généré. Chaque ligne de log contiendra cet identifiant,
 * ce qui permet de retrouver toutes les traces d'une requête donnée.
 * <p>
 * S'exécute en premier (HIGHEST_PRECEDENCE) pour que tous les filtres suivants
 * bénéficient du MDC.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

	static final String REQUEST_ID_HEADER = "X-Request-ID";
	public static final String MDC_KEY = "requestId";

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {

		String requestId = request.getHeader(REQUEST_ID_HEADER);
		if (requestId == null || requestId.isBlank()) {
			requestId = UUID.randomUUID().toString();
		}

		MDC.put(MDC_KEY, requestId);
		response.setHeader(REQUEST_ID_HEADER, requestId);

		try {
			chain.doFilter(request, response);
		} finally {
			// Nettoyage obligatoire : les threads sont réutilisés (pool Tomcat)
			MDC.remove(MDC_KEY);
		}
	}
}
