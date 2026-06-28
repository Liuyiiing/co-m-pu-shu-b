package com.campushub.backend.service.impl;

import com.campushub.backend.common.BusinessException;
import com.campushub.backend.common.ErrorCode;
import com.campushub.backend.common.enums.Role;
import com.campushub.backend.common.enums.UserStatus;
import com.campushub.backend.domain.User;
import com.campushub.backend.dto.LoginRequest;
import com.campushub.backend.dto.RegisterRequest;
import com.campushub.backend.mapper.UserRepository;
import com.campushub.backend.security.PasswordHasher;
import com.campushub.backend.security.TokenService;
import com.campushub.backend.security.TokenStore;
import com.campushub.backend.service.AuthService;
import com.campushub.backend.vo.CurrentUserResponse;
import com.campushub.backend.vo.LoginResponse;
import com.campushub.backend.vo.RefreshTokenResponse;
import com.campushub.backend.vo.RegisterResponse;
import java.time.Duration;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final long ACCESS_TOKEN_EXPIRES_IN = 900L;
    private static final long REFRESH_TOKEN_EXPIRES_IN = 604800L;

    private final UserRepository userRepository;
    private final TokenStore tokenStore;
    private final PasswordHasher passwordHasher;
    private final TokenService tokenService;

    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (userRepository.findByStudentNo(request.studentNo()) != null) {
            throw new BusinessException(ErrorCode.DUPLICATE_STUDENT_NO);
        }

        Role role = request.role() == null ? Role.USER : request.role();
        User user = User.builder()
                .studentNo(request.studentNo())
                .passwordHash(passwordHasher.hash(request.password()))
                .nickname(request.nickname())
                .college(request.college())
                .phoneMasked(maskPhone(request.phone()))
                .role(role)
                .campusVerified(false)
                .creditScore(100)
                .completedTaskCount(0)
                .positiveReviewCount(0)
                .negativeReviewCount(0)
                .status(UserStatus.ACTIVE)
                .deleted(false)
                .build();
        userRepository.insert(user);
        return new RegisterResponse(user.getId(), user.getStudentNo(), user.getNickname(), user.getRole());
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByStudentNo(request.studentNo());
        if (user == null || !passwordHasher.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "学号或密码错误");
        }
        Role loginRole = request.role() == null ? Role.USER : request.role();
        if (user.getRole() != loginRole) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "所选身份与账号角色不匹配");
        }

        String accessToken = tokenService.createAccessToken(user.getId(), user.getRole(), ACCESS_TOKEN_EXPIRES_IN);
        String refreshToken = user.getId() + ":" + UUID.randomUUID();
        tokenStore.saveRefreshToken(user.getId(), refreshToken, Duration.ofSeconds(REFRESH_TOKEN_EXPIRES_IN));
        return new LoginResponse(
                user.getId(),
                user.getRole(),
                accessToken,
                ACCESS_TOKEN_EXPIRES_IN,
                refreshToken,
                REFRESH_TOKEN_EXPIRES_IN
        );
    }

    @Override
    public RefreshTokenResponse refresh(String refreshToken) {
        Long userId = parseRefreshTokenUserId(refreshToken);
        if (!tokenStore.validateRefreshToken(userId, refreshToken)) {
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
        }

        User user = userRepository.findById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
        }
        return new RefreshTokenResponse(
                tokenService.createAccessToken(user.getId(), user.getRole(), ACCESS_TOKEN_EXPIRES_IN),
                ACCESS_TOKEN_EXPIRES_IN
        );
    }

    @Override
    public void logout(Long userId, String refreshToken) {
        tokenStore.deleteRefreshToken(userId, refreshToken);
    }

    @Override
    public CurrentUserResponse getCurrentUser(Long userId) {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "用户不存在");
        }
        return new CurrentUserResponse(
                user.getId(),
                user.getStudentNo(),
                user.getNickname(),
                user.getCollege(),
                user.getRole(),
                user.getCampusVerified(),
                user.getCreditScore(),
                user.getPhoneMasked(),
                user.getCompletedTaskCount(),
                user.getPositiveReviewCount(),
                user.getNegativeReviewCount()
        );
    }

    private Long parseRefreshTokenUserId(String refreshToken) {
        try {
            return Long.parseLong(refreshToken.split(":", 2)[0]);
        } catch (RuntimeException exception) {
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
        }
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
