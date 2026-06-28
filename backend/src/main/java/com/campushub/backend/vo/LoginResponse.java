package com.campushub.backend.vo;

import com.campushub.backend.common.enums.Role;

public record LoginResponse(
        Long userId,
        Role role,
        String accessToken,
        long expiresIn,
        String refreshToken,
        long refreshExpiresIn
) {
}
