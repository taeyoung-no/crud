package com.example.crud.global.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Duration;
import java.util.Date;
import java.util.Optional;
import java.util.function.Function;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtProvider {

	private static final String TYPE = "type";
	private static final String ACCESS = "access";
	private static final String REFRESH = "refresh";
	private static final String SESSION_ID = "sid";

	private final SecretKey key;
	private final long accessExpirationMs;
	private final long refreshExpirationMs;

	public JwtProvider(@Value("${jwt.secret}") String secret,
			@Value("${jwt.access-expiration-ms}") long accessExpirationMs,
			@Value("${jwt.refresh-expiration-ms}") long refreshExpirationMs) {
		this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
		this.accessExpirationMs = accessExpirationMs;
		this.refreshExpirationMs = refreshExpirationMs;
	}

	public String createAccessToken(Long userId) {
		Date now = new Date();
		return Jwts.builder()
				.subject(String.valueOf(userId))
				.claim(TYPE, ACCESS)
				.issuedAt(now)
				.expiration(new Date(now.getTime() + accessExpirationMs))
				.signWith(key)
				.compact();
	}

	public String createRefreshToken(Long userId, String sessionId, String tokenId) {
		Date now = new Date();
		return Jwts.builder()
				.subject(String.valueOf(userId))
				.id(tokenId)
				.claim(SESSION_ID, sessionId)
				.claim(TYPE, REFRESH)
				.issuedAt(now)
				.expiration(new Date(now.getTime() + refreshExpirationMs))
				.signWith(key)
				.compact();
	}

	public Optional<Long> parseAccessToken(String token) {
		return parse(token, ACCESS, claims -> Long.valueOf(claims.getSubject()));
	}

	public Optional<RefreshTokenClaims> parseRefreshToken(String token) {
		return parse(token, REFRESH, claims -> {
			String sessionId = claims.get(SESSION_ID, String.class);
			String tokenId = claims.getId();
			if (sessionId == null || tokenId == null) {
				return null;
			}
			return new RefreshTokenClaims(Long.valueOf(claims.getSubject()), sessionId, tokenId);
		});
	}

	public Duration getAccessExpiration() {
		return Duration.ofMillis(accessExpirationMs);
	}

	public Duration getRefreshExpiration() {
		return Duration.ofMillis(refreshExpirationMs);
	}

	private <T> Optional<T> parse(String token, String expectedType, Function<Claims, T> extractor) {
		try {
			Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
			if (!expectedType.equals(claims.get(TYPE, String.class))) {
				return Optional.empty();
			}
			return Optional.ofNullable(extractor.apply(claims));
		} catch (JwtException | IllegalArgumentException e) {
			return Optional.empty();
		}
	}

}
