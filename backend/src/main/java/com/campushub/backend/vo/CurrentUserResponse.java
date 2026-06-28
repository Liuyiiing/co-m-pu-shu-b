package com.campushub.backend.vo;

import com.campushub.backend.common.enums.Role;

public record CurrentUserResponse(
        Long userId,
        String studentNo,
        String nickname,
        String college,
        Role role,
        Boolean campusVerified,
        Integer creditScore,
        String phoneMasked,
        Integer completedTaskCount,
        Integer positiveReviewCount,
        Integer negativeReviewCount
) {
}
