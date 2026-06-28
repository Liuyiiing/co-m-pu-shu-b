package com.campushub.backend.mapper;

import com.campushub.backend.domain.Review;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ReviewRepository {

    int insert(Review review);

    List<Review> findByRevieweeId(@Param("userId") Long userId);

    List<Review> findByOrderId(@Param("orderId") Long orderId);

    boolean existsByOrderIdAndReviewerId(@Param("orderId") Long orderId, @Param("reviewerId") Long reviewerId);
}
