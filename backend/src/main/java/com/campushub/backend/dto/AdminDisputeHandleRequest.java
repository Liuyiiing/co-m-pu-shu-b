package com.campushub.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record AdminDisputeHandleRequest(
        boolean providerAtFault,
        @NotBlank(message = "resolution 不能为空")
        String resolution
) {
}
