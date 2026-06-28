package com.campushub.backend.controller;

import com.campushub.backend.common.ApiResponse;
import com.campushub.backend.dto.LoginRequest;
import com.campushub.backend.dto.LogoutRequest;
import com.campushub.backend.dto.RefreshTokenRequest;
import com.campushub.backend.dto.RegisterRequest;
import com.campushub.backend.security.AuthenticatedUser;
import com.campushub.backend.security.CurrentUser;
import com.campushub.backend.service.AuthService;
import com.campushub.backend.vo.LoginResponse;
import com.campushub.backend.vo.RefreshTokenResponse;
import com.campushub.backend.vo.RegisterResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ApiResponse<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success(authService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }

    @PostMapping("/refresh")
    public ApiResponse<RefreshTokenResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.success(authService.refresh(request.refreshToken()));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@CurrentUser AuthenticatedUser currentUser, @Valid @RequestBody LogoutRequest request) {
        authService.logout(currentUser.userId(), request.refreshToken());
        return ApiResponse.success(null);
    }
}
