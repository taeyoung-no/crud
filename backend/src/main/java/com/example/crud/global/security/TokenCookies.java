package com.example.crud.global.security;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class TokenCookies {

	public static final String ACCESS_TOKEN = "accessToken";
	public static final String REFRESH_TOKEN = "refreshToken";
	private static final String ACCESS_TOKEN_PATH = "/api";
	private static final String REFRESH_TOKEN_PATH = "/api/users";

	private final JwtProvider jwtProvider;

	public TokenCookies(JwtProvider jwtProvider) {
		this.jwtProvider = jwtProvider;
	}

	public ResponseCookie accessToken(String token) {
		return cookie(ACCESS_TOKEN, token, ACCESS_TOKEN_PATH).maxAge(jwtProvider.getAccessExpiration()).build();
	}

	public ResponseCookie refreshToken(String token) {
		return cookie(REFRESH_TOKEN, token, REFRESH_TOKEN_PATH).maxAge(jwtProvider.getRefreshExpiration()).build();
	}

	public ResponseCookie expiredAccessToken() {
		return cookie(ACCESS_TOKEN, "", ACCESS_TOKEN_PATH).maxAge(0).build();
	}

	public ResponseCookie expiredRefreshToken() {
		return cookie(REFRESH_TOKEN, "", REFRESH_TOKEN_PATH).maxAge(0).build();
	}

	private ResponseCookie.ResponseCookieBuilder cookie(String name, String value, String path) {
		return ResponseCookie.from(name, value)
				.httpOnly(true)
				.secure(true)
				.sameSite("Strict")
				.path(path);
	}

}
