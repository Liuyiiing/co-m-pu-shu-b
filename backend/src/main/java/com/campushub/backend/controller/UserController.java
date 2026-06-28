package com.campushub.backend.controller;

import com.campushub.backend.common.ApiResponse;
import com.campushub.backend.security.AuthenticatedUser;
import com.campushub.backend.security.CurrentUser;
import com.campushub.backend.service.AuthService;
import com.campushub.backend.vo.CurrentUserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final AuthService authService;

    @GetMapping("/me")
    public ApiResponse<CurrentUserResponse> getCurrentUser(@CurrentUser AuthenticatedUser currentUser) {
        return ApiResponse.success(authService.getCurrentUser(currentUser.userId()));
    }
}
