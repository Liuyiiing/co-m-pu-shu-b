package com.campushub.backend.service;

import com.campushub.backend.common.PageResponse;
import com.campushub.backend.dto.AdminDisputeHandleRequest;
import com.campushub.backend.dto.AdminDisputeQuery;
import com.campushub.backend.dto.ConfirmCompletionRequest;
import com.campushub.backend.dto.OrderManageQuery;
import com.campushub.backend.dto.SubmitCompletionRequest;
import com.campushub.backend.vo.AcceptTaskResponse;
import com.campushub.backend.vo.AdminDisputeSummaryResponse;
import com.campushub.backend.vo.OrderDetailResponse;
import com.campushub.backend.vo.ProviderTaskOrderSummaryResponse;
import com.campushub.backend.vo.RequesterTaskOrderSummaryResponse;

public interface OrderService {

    AcceptTaskResponse acceptTask(Long taskId, Long providerId);

    PageResponse<RequesterTaskOrderSummaryResponse> listRequesterTaskOrders(Long requesterId, OrderManageQuery query);

    PageResponse<ProviderTaskOrderSummaryResponse> listProviderTaskOrders(Long providerId, OrderManageQuery query);

    PageResponse<AdminDisputeSummaryResponse> listAdminDisputes(AdminDisputeQuery query, Long adminId);

    void resolveDispute(Long orderId, AdminDisputeHandleRequest request, Long adminId);

    OrderDetailResponse getOrderDetail(Long orderId, Long userId);

    OrderDetailResponse submitCompletion(Long orderId, SubmitCompletionRequest request, Long providerId);

    OrderDetailResponse confirmCompletion(Long orderId, ConfirmCompletionRequest request, Long requesterId);
}
