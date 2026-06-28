package com.campushub.backend.security;

import java.time.Duration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class RedisTokenStore implements TokenStore {

    private static final String REFRESH_TOKEN_PREFIX = "campushub:auth:refresh:";

    private final StringRedisTemplate stringRedisTemplate;

    public RedisTokenStore(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public void saveRefreshToken(Long userId, String tokenId, Duration ttl) {
        stringRedisTemplate.opsForValue().set(buildKey(tokenId), String.valueOf(userId), ttl);
    }

    @Override
    public boolean validateRefreshToken(Long userId, String tokenId) {
        String storedUserId = stringRedisTemplate.opsForValue().get(buildKey(tokenId));
        return String.valueOf(userId).equals(storedUserId);
    }

    @Override
    public void deleteRefreshToken(Long userId, String tokenId) {
        stringRedisTemplate.delete(buildKey(tokenId));
    }

    private String buildKey(String tokenId) {
        return REFRESH_TOKEN_PREFIX + tokenId;
    }
}
