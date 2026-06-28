package com.campushub.backend.service;

import com.campushub.backend.dto.CreateReviewRequest;
import com.campushub.backend.vo.CreateReviewResponse;
import com.campushub.backend.vo.ReviewResponse;
import java.util.List;

public interface ReviewService {

    CreateReviewResponse createReview(Long orderId, CreateReviewRequest request, Long reviewerId);

    List<ReviewResponse> listUserReviews(Long userId);
}
