package com.example.crud.global.security;

import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

	private final JwtProvider jwtProvider;
	private final RefreshTokenStore refreshTokenStore;

	public TokenService(JwtProvider jwtProvider, RefreshTokenStore refreshTokenStore) {
		this.jwtProvider = jwtProvider;
		this.refreshTokenStore = refreshTokenStore;
	}

	public void revoke(String refreshToken) {
		jwtProvider.parseRefreshToken(refreshToken)
				.ifPresent(claims -> refreshTokenStore.delete(claims.sessionId()));
	}

	public Tokens issue(Long userId) {
		String sessionId = UUID.randomUUID().toString();
		String tokenId = UUID.randomUUID().toString();
		refreshTokenStore.save(sessionId, tokenId, jwtProvider.getRefreshExpiration());
		return new Tokens(jwtProvider.createAccessToken(userId),
				jwtProvider.createRefreshToken(userId, sessionId, tokenId));
	}

	public Tokens refresh(String refreshToken) {
		RefreshTokenClaims claims = jwtProvider.parseRefreshToken(refreshToken)
				.orElseThrow(InvalidRefreshTokenException::new);
		String newTokenId = UUID.randomUUID().toString();
		boolean rotated = refreshTokenStore.rotate(
				claims.sessionId(), claims.tokenId(), newTokenId, jwtProvider.getRefreshExpiration());
		if (!rotated) {
			refreshTokenStore.delete(claims.sessionId());
			throw new InvalidRefreshTokenException();
		}
		return new Tokens(jwtProvider.createAccessToken(claims.userId()),
				jwtProvider.createRefreshToken(claims.userId(), claims.sessionId(), newTokenId));
	}

}
