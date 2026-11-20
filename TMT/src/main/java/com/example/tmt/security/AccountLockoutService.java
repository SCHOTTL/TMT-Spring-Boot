package com.example.tmt.security;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.LongSupplier;

import org.springframework.stereotype.Component;

/**
 * A07 - Authentication Failures : verrouille un compte après plusieurs échecs consécutifs.
 * <p>
 * Après MAX_FAILURES tentatives échouées, le compte est verrouillé pendant LOCKOUT_DURATION
 * à compter du dernier échec. Le verrou se lève automatiquement à expiration.
 * <p>
 * Stockage en mémoire — même limitation que RateLimitFilter : non distribué.
 * En architecture multi-instances, remplacer par un compteur Redis (INCR + EXPIRE).
 */
@Component
public class AccountLockoutService {

	static final int MAX_FAILURES = 5;
	static final Duration LOCKOUT_DURATION = Duration.ofMinutes(15);

	private static final class AccountAttempts {
		final AtomicInteger count = new AtomicInteger(0);
		volatile long lastFailureMs;

		AccountAttempts(long now) {
			this.lastFailureMs = now;
		}

		boolean isLockedOut(long now) {
			return count.get() >= MAX_FAILURES
				&& (now - lastFailureMs) < LOCKOUT_DURATION.toMillis();
		}

		boolean isExpired(long now) {
			return (now - lastFailureMs) >= LOCKOUT_DURATION.toMillis();
		}
	}

	private final Map<String, AccountAttempts> attempts = new ConcurrentHashMap<>();
	private final LongSupplier clock;

	public AccountLockoutService() {
		this(System::currentTimeMillis);
	}

	/** Constructeur package-private pour les tests (injection d'une horloge contrôlable). */
	AccountLockoutService(LongSupplier clock) {
		this.clock = clock;
	}

	/** Retourne {@code true} si le compte est verrouillé. */
	public boolean isLocked(String email) {
		AccountAttempts record = attempts.get(normalise(email));
		if (record == null) return false;
		long now = clock.getAsLong();
		if (record.isExpired(now)) {
			attempts.remove(normalise(email));
			return false;
		}
		return record.isLockedOut(now);
	}

	/** Enregistre un échec d'authentification pour ce compte. */
	public void recordFailure(String email) {
		long now = clock.getAsLong();
		attempts.compute(normalise(email), (k, existing) -> {
			if (existing == null || existing.isExpired(now)) {
				AccountAttempts fresh = new AccountAttempts(now);
				fresh.count.incrementAndGet();
				return fresh;
			}
			existing.count.incrementAndGet();
			existing.lastFailureMs = now;
			return existing;
		});
		if (attempts.size() > 10_000) {
			long now2 = clock.getAsLong();
			attempts.values().removeIf(a -> a.isExpired(now2));
		}
	}

	/** Réinitialise le compteur après une authentification réussie. */
	public void resetFailures(String email) {
		attempts.remove(normalise(email));
	}

	private String normalise(String email) {
		return email.toLowerCase().strip();
	}
}
