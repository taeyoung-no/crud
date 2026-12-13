package com.example.crud.global.security;

import java.time.Duration;

public interface RefreshTokenStore {

	void save(String sessionId, String tokenId, Duration ttl);

	boolean rotate(String sessionId, String expectedTokenId, String newTokenId, Duration ttl);

	void delete(String sessionId);

}
