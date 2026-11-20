package com.example.tmt.security;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

/**
 * Limite le nombre de requêtes par adresse IP (équivalent de RatelimiterListener en Symfony).
 * - /api/login : 5 requêtes / 15 minutes (anti brute-force)
 * - reste de /api : 100 requêtes / minute
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10) // s'exécute avant Spring Security
public class RateLimitFilter extends OncePerRequestFilter {

	private record Limit(int maxRequests, Duration window) {}

	private static final Limit LOGIN_LIMIT = new Limit(5, Duration.ofMinutes(15));
	private static final Limit API_LIMIT = new Limit(100, Duration.ofMinutes(1));

	/** Une fenêtre de temps : son début, sa durée et le nombre de requêtes déjà faites. */
	private static final class Window {
		private final long start;
		private final long durationMs;
		private final AtomicInteger count = new AtomicInteger();

		Window(long start, long durationMs) {
			this.start = start;
			this.durationMs = durationMs;
		}

		boolean isExpired(long now) {
			return now - start >= durationMs;
		}
	}

	private final Map<String, Window> windows = new ConcurrentHashMap<>();
	private final boolean enabled;

	public RateLimitFilter(@Value("${app.rate-limit.enabled:true}") boolean enabled) {
		this.enabled = enabled;
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		// Désactivable (utile pour les tests) et limité aux routes /api
		return !enabled || !request.getRequestURI().startsWith("/api");
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {

		boolean isLogin = "/api/login".equals(request.getRequestURI());
		Limit limit = isLogin ? LOGIN_LIMIT : API_LIMIT;
		String key = (isLogin ? "login:" : "api:") + extractClientIp(request);
		long now = System.currentTimeMillis();

		// Nouvelle fenêtre si c'est la première requête ou si l'ancienne a expiré
		Window window = windows.compute(key, (k, existing) ->
			(existing == null || existing.isExpired(now))
				? new Window(now, limit.window().toMillis())
				: existing);

		if (window.count.incrementAndGet() > limit.maxRequests()) {
			long retryAfterSeconds = (window.start + window.durationMs - now) / 1000 + 1;
			// A09 - Security Logging : chaque dépassement est tracé avec l'IP et l'endpoint
			log.warn("AUDIT - Rate limit dépassé : ip={}, uri={}, retryAfter={}s",
				extractClientIp(request), request.getRequestURI(), retryAfterSeconds);
			response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
			response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			response.getWriter().write("{\"error\":\"Trop de requêtes, réessayez plus tard\"}");
			return;
		}

		// Ménage pour éviter que la map grossisse indéfiniment
		if (windows.size() > 10_000) {
			windows.values().removeIf(w -> w.isExpired(now));
		}

		chain.doFilter(request, response);
	}

	/**
	 * A07 - Authentication Failures : extrait l'IP réelle du client en tenant compte des proxys.
	 * X-Forwarded-For: client, proxy1, proxy2 — le premier élément est l'IP du client original.
	 * Pré-requis : l'application doit être derrière un reverse proxy de confiance.
	 */
	private String extractClientIp(HttpServletRequest request) {
		String forwarded = request.getHeader("X-Forwarded-For");
		if (forwarded != null && !forwarded.isBlank()) {
			return forwarded.split(",")[0].trim();
		}
		return request.getRemoteAddr();
	}
}