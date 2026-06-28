package com.campushub.backend.security;

import com.campushub.backend.common.enums.Role;

public record AuthenticatedUser(
        Long userId,
        Role role
) {
}
