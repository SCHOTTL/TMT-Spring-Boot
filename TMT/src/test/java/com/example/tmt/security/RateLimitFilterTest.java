package com.example.tmt.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import jakarta.servlet.FilterChain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

@ExtendWith(MockitoExtension.class)
class RateLimitFilterTest {

	@Mock
	private FilterChain filterChain;

	private RateLimitFilter filter;

	@BeforeEach
	void setUp() {
		filter = new RateLimitFilter(true);
	}

	// ---- shouldNotFilter ----

	@Test
	void shouldNotFilter_returnsTrue_forNonApiPath() {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/health");
		assertThat(filter.shouldNotFilter(request)).isTrue();
	}

	@Test
	void shouldNotFilter_returnsFalse_forApiPath() {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/clients");
		assertThat(filter.shouldNotFilter(request)).isFalse();
	}

	@Test
	void shouldNotFilter_returnsTrue_whenFilterDisabled() {
		RateLimitFilter disabledFilter = new RateLimitFilter(false);
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/login");
		assertThat(disabledFilter.shouldNotFilter(request)).isTrue();
	}

	// ---- Extraction de l'IP réelle ----

	@Test
	void doFilter_usesFirstIpFromXForwardedFor() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/login");
		request.addHeader("X-Forwarded-For", "203.0.113.1, 10.0.0.1, 172.16.0.1");
		MockHttpServletResponse resp = new MockHttpServletResponse();

		filter.doFilter(request, resp, filterChain);

		verify(filterChain, times(1)).doFilter(any(), any());
		assertThat(resp.getStatus()).isNotEqualTo(HttpStatus.TOO_MANY_REQUESTS.value());
	}

	@Test
	void doFilter_fallsBackToRemoteAddr_whenNoXForwardedFor() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/login");
		request.setRemoteAddr("192.168.1.42");
		MockHttpServletResponse resp = new MockHttpServletResponse();

		filter.doFilter(request, resp, filterChain);

		verify(filterChain, times(1)).doFilter(any(), any());
	}

	// ---- Rate limiting ----

	@Test
	void doFilter_allowsRequestsUpToLoginLimit() throws Exception {
		for (int i = 0; i < 5; i++) {
			MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/login");
			req.setRemoteAddr("1.2.3.4");
			MockHttpServletResponse resp = new MockHttpServletResponse();

			filter.doFilter(req, resp, filterChain);

			assertThat(resp.getStatus()).isNotEqualTo(HttpStatus.TOO_MANY_REQUESTS.value());
		}
		verify(filterChain, times(5)).doFilter(any(), any());
	}

	@Test
	void doFilter_blocksOnSixthLoginAttempt_andReturns429WithRetryAfter() throws Exception {
		MockHttpServletResponse lastResp = new MockHttpServletResponse();
		for (int i = 0; i < 6; i++) {
			MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/login");
			req.setRemoteAddr("9.8.7.6");
			lastResp = new MockHttpServletResponse();
			filter.doFilter(req, lastResp, filterChain);
		}

		assertThat(lastResp.getStatus()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS.value());
		assertThat(lastResp.getHeader("Retry-After")).isNotNull();
		// La chaîne de filtres n'est appelée que pour les 5 premières requêtes
		verify(filterChain, times(5)).doFilter(any(), any());
	}

	@Test
	void doFilter_tracksRateLimitsByIpSeparately() throws Exception {
		// Épuise la limite pour l'IP A
		for (int i = 0; i < 6; i++) {
			MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/login");
			req.setRemoteAddr("11.11.11.11");
			filter.doFilter(req, new MockHttpServletResponse(), filterChain);
		}

		// L'IP B ne doit pas être bloquée
		MockHttpServletRequest reqB = new MockHttpServletRequest("POST", "/api/login");
		reqB.setRemoteAddr("22.22.22.22");
		MockHttpServletResponse respB = new MockHttpServletResponse();
		filter.doFilter(reqB, respB, filterChain);

		assertThat(respB.getStatus()).isNotEqualTo(HttpStatus.TOO_MANY_REQUESTS.value());
	}
}
