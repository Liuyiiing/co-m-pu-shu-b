package com.campushub.backend.vo;

import com.campushub.backend.common.enums.Role;

public record RegisterResponse(
        Long userId,
        String studentNo,
        String nickname,
        Role role
) {
}
