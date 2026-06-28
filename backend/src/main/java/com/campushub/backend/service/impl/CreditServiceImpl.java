package com.campushub.backend.service.impl;

import com.campushub.backend.domain.Review;
import com.campushub.backend.domain.User;
import com.campushub.backend.mapper.ReviewRepository;
import com.campushub.backend.mapper.UserRepository;
import com.campushub.backend.service.CreditService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreditServiceImpl implements CreditService {

    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;

    @Override
    public void recalculateUserCredit(Long userId) {
        User user = userRepository.findById(userId);
        if (user == null) {
            return;
        }

        List<Review> reviews = reviewRepository.findByRevieweeId(userId);
        int score = 100;
        int positive = 0;
        int negative = 0;
        for (Review review : reviews) {
            int rating = review.getRating() == null ? 3 : review.getRating();
            if (rating >= 4) {
                positive++;
            }
            if (rating <= 2) {
                negative++;
            }
            score += switch (rating) {
                case 5 -> 2;
                case 4 -> 1;
                case 2 -> -1;
                case 1 -> -2;
                default -> 0;
            };
        }
        user.setPositiveReviewCount(positive);
        user.setNegativeReviewCount(negative);
        user.setCreditScore(Math.max(0, Math.min(150, score)));
        userRepository.update(user);
    }
}
