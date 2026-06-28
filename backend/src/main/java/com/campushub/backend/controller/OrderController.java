package com.campushub.backend.controller;

import com.campushub.backend.common.ApiResponse;
import com.campushub.backend.common.PageResponse;
import com.campushub.backend.dto.ConfirmCompletionRequest;
import com.campushub.backend.dto.OrderManageQuery;
import com.campushub.backend.dto.SubmitCompletionRequest;
import com.campushub.backend.security.AuthenticatedUser;
import com.campushub.backend.security.CurrentUser;
import com.campushub.backend.service.OrderService;
import com.campushub.backend.vo.AcceptTaskResponse;
import com.campushub.backend.vo.OrderDetailResponse;
import com.campushub.backend.vo.ProviderTaskOrderSummaryResponse;
import com.campushub.backend.vo.RequesterTaskOrderSummaryResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/tasks/{taskId}/accept")
    public ApiResponse<AcceptTaskResponse> acceptTask(
            @PathVariable Long taskId,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        return ApiResponse.success(orderService.acceptTask(taskId, currentUser.userId()));
    }

    @GetMapping("/me/requester-tasks")
    public ApiResponse<PageResponse<RequesterTaskOrderSummaryResponse>> listRequesterTaskOrders(
            @Valid @ModelAttribute OrderManageQuery query,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        return ApiResponse.success(orderService.listRequesterTaskOrders(currentUser.userId(), query));
    }

    @GetMapping("/me/provider-orders")
    public ApiResponse<PageResponse<ProviderTaskOrderSummaryResponse>> listProviderTaskOrders(
            @Valid @ModelAttribute OrderManageQuery query,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        return ApiResponse.success(orderService.listProviderTaskOrders(currentUser.userId(), query));
    }

    @GetMapping("/orders/{orderId}")
    public ApiResponse<OrderDetailResponse> getOrderDetail(
            @PathVariable Long orderId,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        return ApiResponse.success(orderService.getOrderDetail(orderId, currentUser.userId()));
    }

    @PostMapping("/orders/{orderId}/completion")
    public ApiResponse<OrderDetailResponse> submitCompletion(
            @PathVariable Long orderId,
            @Valid @RequestBody SubmitCompletionRequest request,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        return ApiResponse.success(orderService.submitCompletion(orderId, request, currentUser.userId()));
    }

    @PostMapping("/orders/{orderId}/confirmation")
    public ApiResponse<OrderDetailResponse> confirmCompletion(
            @PathVariable Long orderId,
            @Valid @RequestBody ConfirmCompletionRequest request,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        return ApiResponse.success(orderService.confirmCompletion(orderId, request, currentUser.userId()));
    }
}
