package com.campushub.backend.service;

import com.campushub.backend.dto.LoginRequest;
import com.campushub.backend.dto.RegisterRequest;
import com.campushub.backend.vo.CurrentUserResponse;
import com.campushub.backend.vo.LoginResponse;
import com.campushub.backend.vo.RefreshTokenResponse;
import com.campushub.backend.vo.RegisterResponse;

public interface AuthService {

    RegisterResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    RefreshTokenResponse refresh(String refreshToken);

    void logout(Long userId, String refreshToken);

    CurrentUserResponse getCurrentUser(Long userId);
}
