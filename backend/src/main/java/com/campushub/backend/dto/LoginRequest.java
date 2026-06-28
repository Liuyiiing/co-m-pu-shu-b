package com.campushub.backend.dto;

import com.campushub.backend.common.enums.Role;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "studentNo 不能为空")
        String studentNo,
        @NotBlank(message = "password 不能为空")
        String password,
        Role role
) {
}
