package com.example.crud.global.security;

import static org.assertj.core.api.Assertions.assertThat;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class JwtProviderTest {

	private static final String SECRET = base64("test-secret-key-must-be-32-bytes");
	private static final String OTHER_SECRET = base64("other-secret-key-also-32-bytes!!");
	private static final long ONE_HOUR = 3_600_000L;

	private final JwtProvider jwtProvider = new JwtProvider(SECRET, ONE_HOUR, ONE_HOUR);

	@Test
	@DisplayName("액세스 토큰 발급과 파싱")
	void createAndParseAccessToken() {
		String token = jwtProvider.createAccessToken(1L);

		assertThat(jwtProvider.parseAccessToken(token)).contains(1L);
	}

	@Test
	@DisplayName("리프레시 토큰 발급과 파싱")
	void createAndParseRefreshToken() {
		String token = jwtProvider.createRefreshToken(1L, "session", "token");

		assertThat(jwtProvider.parseRefreshToken(token)).contains(new RefreshTokenClaims(1L, "session", "token"));
	}

	@Test
	@DisplayName("다른 키로 서명한 토큰")
	void signedWithOtherKey() {
		String token = new JwtProvider(OTHER_SECRET, ONE_HOUR, ONE_HOUR).createAccessToken(1L);

		assertThat(jwtProvider.parseAccessToken(token)).isEmpty();
	}

	@Test
	@DisplayName("만료된 토큰")
	void expired() {
		String token = new JwtProvider(SECRET, -1_000L, ONE_HOUR).createAccessToken(1L);

		assertThat(jwtProvider.parseAccessToken(token)).isEmpty();
	}

	@Test
	@DisplayName("JWT 형식")
	void notJwt() {
		assertThat(jwtProvider.parseAccessToken("not-a-jwt")).isEmpty();
		assertThat(jwtProvider.parseAccessToken("")).isEmpty();
	}

	private static String base64(String value) {
		return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
	}

}
