package com.campushub.backend.service.impl;

import com.campushub.backend.common.BusinessException;
import com.campushub.backend.common.ErrorCode;
import com.campushub.backend.common.enums.NotificationType;
import com.campushub.backend.common.enums.OrderStatus;
import com.campushub.backend.common.enums.RelatedResourceType;
import com.campushub.backend.common.enums.ReviewDirection;
import com.campushub.backend.design.NotificationEvent;
import com.campushub.backend.domain.Review;
import com.campushub.backend.domain.Task;
import com.campushub.backend.domain.TaskOrder;
import com.campushub.backend.dto.CreateReviewRequest;
import com.campushub.backend.mapper.OrderRepository;
import com.campushub.backend.mapper.ReviewRepository;
import com.campushub.backend.mapper.TaskRepository;
import com.campushub.backend.service.CreditService;
import com.campushub.backend.service.NotificationService;
import com.campushub.backend.service.ReviewService;
import com.campushub.backend.vo.CreateReviewResponse;
import com.campushub.backend.vo.ReviewResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderRepository orderRepository;
    private final TaskRepository taskRepository;
    private final CreditService creditService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public CreateReviewResponse createReview(Long orderId, CreateReviewRequest request, Long reviewerId) {
        TaskOrder order = orderRepository.findById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "订单不存在");
        }
        Task task = taskRepository.findById(order.getTaskId());
        if (task == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "任务不存在");
        }
        if (order.getOrderStatus() != OrderStatus.COMPLETED) {
            throw new BusinessException(ErrorCode.ORDER_STATE_CONFLICT, "订单完成后才能评价");
        }
        if (reviewRepository.existsByOrderIdAndReviewerId(orderId, reviewerId)) {
            throw new BusinessException(ErrorCode.REVIEW_ALREADY_EXISTS);
        }

        ReviewDirection direction;
        Long expectedReviewee;
        if (task.getRequesterId().equals(reviewerId)) {
            direction = ReviewDirection.REQUESTER_TO_PROVIDER;
            expectedReviewee = order.getProviderId();
        } else if (order.getProviderId().equals(reviewerId)) {
            direction = ReviewDirection.PROVIDER_TO_REQUESTER;
            expectedReviewee = task.getRequesterId();
        } else {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只有订单双方可以评价");
        }
        if (!expectedReviewee.equals(request.revieweeId())) {
            throw new BusinessException(ErrorCode.INVALID_PARAM, "被评价人必须是订单另一方");
        }

        Review review = Review.builder()
                .orderId(orderId)
                .taskId(task.getId())
                .reviewerId(reviewerId)
                .revieweeId(request.revieweeId())
                .direction(direction)
                .rating(request.rating())
                .content(request.content())
                .isVisible(true)
                .build();
        reviewRepository.insert(review);
        creditService.recalculateUserCredit(request.revieweeId());
        notificationService.createNotification(NotificationEvent.builder()
                .type(NotificationType.REVIEW_CREATED)
                .receiverId(request.revieweeId())
                .senderId(reviewerId)
                .relatedType(RelatedResourceType.REVIEW)
                .relatedId(review.getId())
                .build());
        return new CreateReviewResponse(review.getId(), orderId, request.rating());
    }

    @Override
    public List<ReviewResponse> listUserReviews(Long userId) {
        return reviewRepository.findByRevieweeId(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    private ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getOrderId(),
                review.getReviewerId(),
                review.getRevieweeId(),
                review.getRating(),
                review.getContent(),
                review.getCreatedAt()
        );
    }
}
