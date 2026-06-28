package com.campushub.backend.security;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("test")
public class InMemoryTokenStore implements TokenStore {

    private final Map<String, Instant> refreshTokens = new ConcurrentHashMap<>();

    @Override
    public void saveRefreshToken(Long userId, String tokenId, Duration ttl) {
        refreshTokens.put(buildKey(tokenId), Instant.now().plus(ttl));
    }

    @Override
    public boolean validateRefreshToken(Long userId, String tokenId) {
        Instant expiryTime = refreshTokens.get(buildKey(tokenId));
        if (expiryTime == null) {
            return false;
        }

        if (expiryTime.isBefore(Instant.now())) {
            refreshTokens.remove(buildKey(tokenId));
            return false;
        }

        return true;
    }

    @Override
    public void deleteRefreshToken(Long userId, String tokenId) {
        refreshTokens.remove(buildKey(tokenId));
    }

    private String buildKey(String tokenId) {
        return "campushub:auth:refresh:" + tokenId;
    }
}
