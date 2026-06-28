package com.campushub.backend.mapper;

import com.campushub.backend.domain.TaskOrder;
import com.campushub.backend.dto.AdminDisputeQuery;
import com.campushub.backend.dto.OrderManageQuery;
import com.campushub.backend.vo.AdminDisputeRowResponse;
import com.campushub.backend.vo.AdminDisputeSummaryResponse;
import com.campushub.backend.vo.ProviderTaskOrderSummaryResponse;
import com.campushub.backend.vo.RequesterTaskOrderSummaryResponse;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface OrderRepository {

    int insert(TaskOrder order);

    TaskOrder findById(@Param("id") Long id);

    TaskOrder findActiveByTaskId(@Param("taskId") Long taskId);

    List<RequesterTaskOrderSummaryResponse> findRequesterTaskOrders(
            @Param("requesterId") Long requesterId,
            @Param("query") OrderManageQuery query
    );

    long countRequesterTaskOrders(@Param("requesterId") Long requesterId);

    List<ProviderTaskOrderSummaryResponse> findProviderTaskOrders(
            @Param("providerId") Long providerId,
            @Param("query") OrderManageQuery query
    );

    long countProviderTaskOrders(@Param("providerId") Long providerId);

    List<AdminDisputeRowResponse> findAdminDisputePage(@Param("query") AdminDisputeQuery query);

    long countAdminDisputePage();

    int update(TaskOrder order);
}
