package com.example.tmt.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AccountLockoutServiceTest {

	private AtomicLong fakeTime;
	private AccountLockoutService service;

	@BeforeEach
	void setUp() {
		fakeTime = new AtomicLong(1_000_000L);
		service = new AccountLockoutService(fakeTime::get);
	}

	// ---- isLocked ----

	@Test
	void isLocked_returnsFalse_whenNoFailures() {
		assertThat(service.isLocked("user@test.com")).isFalse();
	}

	@Test
	void isLocked_returnsFalse_whenBelowMaxFailures() {
		for (int i = 0; i < AccountLockoutService.MAX_FAILURES - 1; i++) {
			service.recordFailure("user@test.com");
		}
		assertThat(service.isLocked("user@test.com")).isFalse();
	}

	@Test
	void isLocked_returnsTrue_afterMaxFailures() {
		for (int i = 0; i < AccountLockoutService.MAX_FAILURES; i++) {
			service.recordFailure("user@test.com");
		}
		assertThat(service.isLocked("user@test.com")).isTrue();
	}

	@Test
	void isLocked_returnsFalse_afterLockoutDurationExpires() {
		for (int i = 0; i < AccountLockoutService.MAX_FAILURES; i++) {
			service.recordFailure("user@test.com");
		}
		// Avance le temps au-delà de la durée de verrouillage
		fakeTime.addAndGet(AccountLockoutService.LOCKOUT_DURATION.toMillis() + 1);

		assertThat(service.isLocked("user@test.com")).isFalse();
	}

	// ---- resetFailures ----

	@Test
	void resetFailures_unblocksLockedAccount() {
		for (int i = 0; i < AccountLockoutService.MAX_FAILURES; i++) {
			service.recordFailure("user@test.com");
		}
		assertThat(service.isLocked("user@test.com")).isTrue();

		service.resetFailures("user@test.com");

		assertThat(service.isLocked("user@test.com")).isFalse();
	}

	@Test
	void resetFailures_onUnknownEmail_doesNotThrow() {
		assertThatCode(() -> service.resetFailures("nobody@test.com"))
			.doesNotThrowAnyException();
	}

	// ---- Normalisation ----

	@Test
	void recordFailure_isCaseInsensitive() {
		for (int i = 0; i < AccountLockoutService.MAX_FAILURES; i++) {
			service.recordFailure("User@Test.COM");
		}
		assertThat(service.isLocked("user@test.com")).isTrue();
		assertThat(service.isLocked("USER@TEST.COM")).isTrue();
	}

	// ---- Réinitialisation de fenêtre ----

	@Test
	void recordFailure_afterWindowExpiry_startsNewWindow() {
		// Accumule MAX - 1 échecs
		for (int i = 0; i < AccountLockoutService.MAX_FAILURES - 1; i++) {
			service.recordFailure("user@test.com");
		}
		// La fenêtre expire
		fakeTime.addAndGet(AccountLockoutService.LOCKOUT_DURATION.toMillis() + 1);
		// Un seul nouvel échec dans la nouvelle fenêtre ne doit pas verrouiller
		service.recordFailure("user@test.com");

		assertThat(service.isLocked("user@test.com")).isFalse();
	}
}
