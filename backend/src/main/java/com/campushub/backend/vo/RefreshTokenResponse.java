package com.campushub.backend.vo;

public record RefreshTokenResponse(
        String accessToken,
        long expiresIn
) {
}
