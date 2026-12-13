package com.example.crud.global.security;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class InMemoryRefreshTokenStore implements RefreshTokenStore {

	private final Map<String, Entry> entries = new ConcurrentHashMap<>();

	@Override
	public void save(String sessionId, String tokenId, Duration ttl) {
		entries.put(sessionId, new Entry(tokenId, Instant.now().plus(ttl)));
	}

	@Override
	public boolean rotate(String sessionId, String expectedTokenId, String newTokenId, Duration ttl) {
		Instant now = Instant.now();
		boolean[] rotated = {false};
		entries.computeIfPresent(sessionId, (key, entry) -> {
			if (entry.isExpired(now)) {
				return null;
			}
			if (!entry.tokenId().equals(expectedTokenId)) {
				return entry;
			}
			rotated[0] = true;
			return new Entry(newTokenId, now.plus(ttl));
		});
		return rotated[0];
	}

	@Override
	public void delete(String sessionId) {
		entries.remove(sessionId);
	}

	private record Entry(String tokenId, Instant expiresAt) {

		boolean isExpired(Instant now) {
			return !now.isBefore(expiresAt);
		}

	}

}
