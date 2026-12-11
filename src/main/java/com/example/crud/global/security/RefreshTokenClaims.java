package com.example.crud.global.security;

public record RefreshTokenClaims(Long userId, String sessionId, String tokenId) {
}
