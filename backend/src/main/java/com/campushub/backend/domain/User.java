package com.campushub.backend.domain;

import com.campushub.backend.common.enums.Role;
import com.campushub.backend.common.enums.UserStatus;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private Long id;
    private String studentNo;
    private String passwordHash;
    private String nickname;
    private String college;
    private byte[] phoneCiphertext;
    private String phoneMasked;
    private String email;
    private Role role;
    private Boolean campusVerified;
    private Integer creditScore;
    private Integer completedTaskCount;
    private Integer positiveReviewCount;
    private Integer negativeReviewCount;
    private UserStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean deleted;

    public void increaseCompletedTaskCount() {
        int currentCount = completedTaskCount == null ? 0 : completedTaskCount;
        this.completedTaskCount = currentCount + 1;
    }

    public void updateCredit(int scoreDelta) {
        int currentScore = creditScore == null ? 100 : creditScore;
        this.creditScore = currentScore + scoreDelta;
    }
}
