package com.campushub.backend.security;

import java.time.Duration;

public interface TokenStore {

    void saveRefreshToken(Long userId, String tokenId, Duration ttl);

    boolean validateRefreshToken(Long userId, String tokenId);

    void deleteRefreshToken(Long userId, String tokenId);
}
