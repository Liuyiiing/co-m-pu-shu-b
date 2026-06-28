package com.campushub.backend.dto;

import com.campushub.backend.common.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "studentNo 不能为空")
        @Size(min = 6, max = 32, message = "studentNo 长度应为 6-32")
        String studentNo,
        @NotBlank(message = "password 不能为空")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$", message = "password 至少 8 位且必须包含字母和数字")
        String password,
        @NotBlank(message = "nickname 不能为空")
        @Size(max = 64, message = "nickname 长度不能超过 64")
        String nickname,
        @Size(max = 128, message = "college 长度不能超过 128")
        String college,
        @Size(max = 32, message = "phone 长度不能超过 32")
        String phone,
        Role role
) {
}
