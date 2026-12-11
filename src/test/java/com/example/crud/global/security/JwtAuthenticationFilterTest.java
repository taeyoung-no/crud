package com.example.crud.global.security;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

class JwtAuthenticationFilterTest {

	private static final String SECRET = Base64.getEncoder()
			.encodeToString("test-secret-key-must-be-32-bytes".getBytes(StandardCharsets.UTF_8));

	private final JwtProvider jwtProvider = new JwtProvider(SECRET, 3_600_000L, 3_600_000L);
	private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtProvider);

	@AfterEach
	void clearAuthentication() {
		SecurityContextHolder.clearContext();
	}

	@Test
	@DisplayName("유효한 토큰")
	void validToken() throws Exception {
		MockFilterChain chain = new MockFilterChain();

		filter.doFilter(requestWithAccessToken(jwtProvider.createAccessToken(1L)), new MockHttpServletResponse(), chain);

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		assertThat(authentication).isNotNull();
		assertThat(authentication.getPrincipal()).isEqualTo(1L);
		assertThat(chain.getRequest()).isNotNull();
	}

	@Test
	@DisplayName("액세스 토큰 쿠키 누락")
	void noCookie() throws Exception {
		MockFilterChain chain = new MockFilterChain();

		filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), chain);

		assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
		assertThat(chain.getRequest()).isNotNull();
	}

	@Test
	@DisplayName("잘못된 토큰")
	void invalidToken() throws Exception {
		MockFilterChain chain = new MockFilterChain();

		filter.doFilter(requestWithAccessToken("not-a-jwt"), new MockHttpServletResponse(), chain);

		assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
		assertThat(chain.getRequest()).isNotNull();
	}

	@Test
	@DisplayName("리프레시 토큰")
	void refreshToken() throws Exception {
		MockFilterChain chain = new MockFilterChain();

		filter.doFilter(requestWithAccessToken(jwtProvider.createRefreshToken(1L, "session", "token")),
				new MockHttpServletResponse(), chain);

		assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
		assertThat(chain.getRequest()).isNotNull();
	}

	@Test
	@DisplayName("Authorization 헤더는 무시")
	void authorizationHeader() throws Exception {
		MockFilterChain chain = new MockFilterChain();
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + jwtProvider.createAccessToken(1L));

		filter.doFilter(request, new MockHttpServletResponse(), chain);

		assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
		assertThat(chain.getRequest()).isNotNull();
	}

	private static MockHttpServletRequest requestWithAccessToken(String token) {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setCookies(new Cookie(TokenCookies.ACCESS_TOKEN, token));
		return request;
	}

}
