package com.campushub.backend.controller;

import com.campushub.backend.common.ApiResponse;
import com.campushub.backend.dto.CreateReviewRequest;
import com.campushub.backend.security.AuthenticatedUser;
import com.campushub.backend.security.CurrentUser;
import com.campushub.backend.service.ReviewService;
import com.campushub.backend.vo.CreateReviewResponse;
import com.campushub.backend.vo.ReviewResponse;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/orders/{orderId}/reviews")
    public ApiResponse<CreateReviewResponse> createReview(
            @PathVariable Long orderId,
            @Valid @RequestBody CreateReviewRequest request,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        return ApiResponse.success(reviewService.createReview(orderId, request, currentUser.userId()));
    }

    @GetMapping("/users/{userId}/reviews")
    public ApiResponse<List<ReviewResponse>> getUserReviews(@PathVariable Long userId) {
        return ApiResponse.success(reviewService.listUserReviews(userId));
    }
}
