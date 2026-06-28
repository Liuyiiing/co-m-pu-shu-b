package com.campushub.backend.service.impl;

import com.campushub.backend.common.BusinessException;
import com.campushub.backend.common.ErrorCode;
import com.campushub.backend.common.PageResponse;
import com.campushub.backend.common.enums.ActionType;
import com.campushub.backend.common.enums.NotificationType;
import com.campushub.backend.common.enums.OrderStatus;
import com.campushub.backend.common.enums.RelatedResourceType;
import com.campushub.backend.common.enums.Role;
import com.campushub.backend.common.enums.TaskStatus;
import com.campushub.backend.domain.CompletionProof;
import com.campushub.backend.domain.Task;
import com.campushub.backend.domain.TaskOrder;
import com.campushub.backend.domain.TaskStatusLog;
import com.campushub.backend.domain.User;
import com.campushub.backend.design.NotificationEvent;
import com.campushub.backend.design.TaskStateContext;
import com.campushub.backend.design.TaskStateHandlerFactory;
import com.campushub.backend.design.TaskStateTransition;
import com.campushub.backend.dto.AdminDisputeHandleRequest;
import com.campushub.backend.dto.AdminDisputeQuery;
import com.campushub.backend.dto.ConfirmCompletionRequest;
import com.campushub.backend.dto.OrderManageQuery;
import com.campushub.backend.dto.SubmitCompletionRequest;
import com.campushub.backend.mapper.CompletionProofRepository;
import com.campushub.backend.mapper.OrderRepository;
import com.campushub.backend.mapper.StatusLogRepository;
import com.campushub.backend.mapper.TaskRepository;
import com.campushub.backend.mapper.UserRepository;
import com.campushub.backend.service.OrderService;
import com.campushub.backend.service.NotificationService;
import com.campushub.backend.vo.AcceptTaskResponse;
import com.campushub.backend.vo.AdminDisputeRowResponse;
import com.campushub.backend.vo.AdminDisputeSummaryResponse;
import com.campushub.backend.vo.CompletionProofResponse;
import com.campushub.backend.vo.OrderDetailResponse;
import com.campushub.backend.vo.ProviderTaskOrderSummaryResponse;
import com.campushub.backend.vo.RequesterTaskOrderSummaryResponse;
import com.campushub.backend.vo.TaskStatusLogResponse;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final int PROVIDER_FAULT_CREDIT_PENALTY = -10;

    private final TaskRepository taskRepository;
    private final OrderRepository orderRepository;
    private final StatusLogRepository statusLogRepository;
    private final CompletionProofRepository completionProofRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final TaskStateHandlerFactory taskStateHandlerFactory;

    @Override
    @Transactional
    public AcceptTaskResponse acceptTask(Long taskId, Long providerId) {
        Task task = loadTaskForUpdate(taskId);
        if (task.getRequesterId().equals(providerId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "不能接自己发布的任务");
        }
        if (task.getAuditStatus() != com.campushub.backend.common.enums.AuditStatus.APPROVED) {
            throw new BusinessException(ErrorCode.ORDER_STATE_CONFLICT, "任务尚未审核通过");
        }
        if (task.getBusinessStatus() != TaskStatus.OPEN) {
            throw new BusinessException(ErrorCode.TASK_NOT_OPEN);
        }
        if (orderRepository.findActiveByTaskId(taskId) != null) {
            throw new BusinessException(ErrorCode.ORDER_STATE_CONFLICT, "任务已有有效订单");
        }

        TaskStateTransition transition = taskStateHandlerFactory.getHandler(TaskStatus.OPEN)
                .validateAndNext(ActionType.ACCEPT, new TaskStateContext(task, null, providerId));
        TaskOrder order = TaskOrder.builder()
                .taskId(taskId)
                .providerId(providerId)
                .orderStatus(transition.nextOrderStatus())
                .version(0)
                .build();
        order.accept();
        orderRepository.insert(order);

        changeTaskStatus(task, transition.nextTaskStatus());
        taskRepository.update(task);
        insertLog(task, order.getId(), TaskStatus.OPEN, transition.nextTaskStatus(), ActionType.ACCEPT, providerId, Role.USER, "用户接单");
        notificationService.createNotification(NotificationEvent.builder()
                .type(NotificationType.TASK_ACCEPTED)
                .receiverId(task.getRequesterId())
                .senderId(providerId)
                .relatedType(RelatedResourceType.ORDER)
                .relatedId(order.getId())
                .build());
        return new AcceptTaskResponse(order.getId(), taskId, order.getOrderStatus(), task.getBusinessStatus());
    }

    @Override
    public PageResponse<RequesterTaskOrderSummaryResponse> listRequesterTaskOrders(Long requesterId, OrderManageQuery query) {
        long total = orderRepository.countRequesterTaskOrders(requesterId);
        if (total == 0) {
            return PageResponse.empty(query.getPageNum(), query.getPageSize());
        }
        return new PageResponse<>(
                total,
                query.getPageNum(),
                query.getPageSize(),
                orderRepository.findRequesterTaskOrders(requesterId, query)
        );
    }

    @Override
    public PageResponse<ProviderTaskOrderSummaryResponse> listProviderTaskOrders(Long providerId, OrderManageQuery query) {
        long total = orderRepository.countProviderTaskOrders(providerId);
        if (total == 0) {
            return PageResponse.empty(query.getPageNum(), query.getPageSize());
        }
        return new PageResponse<>(
                total,
                query.getPageNum(),
                query.getPageSize(),
                orderRepository.findProviderTaskOrders(providerId, query)
        );
    }

    @Override
    public PageResponse<AdminDisputeSummaryResponse> listAdminDisputes(AdminDisputeQuery query, Long adminId) {
        ensureAdmin(adminId);
        long total = orderRepository.countAdminDisputePage();
        if (total == 0) {
            return PageResponse.empty(query.getPageNum(), query.getPageSize());
        }
        List<AdminDisputeSummaryResponse> records = orderRepository.findAdminDisputePage(query).stream()
                .map(this::toAdminDisputeSummary)
                .toList();
        return new PageResponse<>(total, query.getPageNum(), query.getPageSize(), records);
    }

    @Override
    @Transactional
    public void resolveDispute(Long orderId, AdminDisputeHandleRequest request, Long adminId) {
        ensureAdmin(adminId);
        TaskOrder order = loadOrder(orderId);
        Task task = loadTaskForUpdate(order.getTaskId());
        if (order.getOrderStatus() != OrderStatus.DISPUTED || task.getBusinessStatus() != TaskStatus.DISPUTED) {
            throw new BusinessException(ErrorCode.ORDER_STATE_CONFLICT, "当前订单不处于争议中状态");
        }

        ActionType action = request.providerAtFault() ? ActionType.ADMIN_CANCEL : ActionType.ADMIN_COMPLETE;
        TaskStateTransition transition = taskStateHandlerFactory.getHandler(TaskStatus.DISPUTED)
                .validateAndNext(action, new TaskStateContext(task, order, adminId));

        if (request.providerAtFault()) {
            order.cancel(adminId, request.resolution());
            penalizeProvider(order.getProviderId());
        } else {
            order.confirmCompletion();
            increaseCompletedTaskCount(task.getRequesterId());
            increaseCompletedTaskCount(order.getProviderId());
        }

        orderRepository.update(order);
        changeTaskStatus(task, transition.nextTaskStatus());
        taskRepository.update(task);
        insertLog(task, orderId, TaskStatus.DISPUTED, transition.nextTaskStatus(), action, adminId, Role.ADMIN, request.resolution());

        notifyDisputeResolution(task, order, request, adminId);
    }

    @Override
    public OrderDetailResponse getOrderDetail(Long orderId, Long userId) {
        TaskOrder order = loadOrder(orderId);
        Task task = loadTask(order.getTaskId());
        ensureParticipant(task, order, userId);
        return toOrderDetail(order, task);
    }

    @Override
    @Transactional
    public OrderDetailResponse submitCompletion(Long orderId, SubmitCompletionRequest request, Long providerId) {
        TaskOrder order = loadOrder(orderId);
        Task task = loadTaskForUpdate(order.getTaskId());
        if (!order.getProviderId().equals(providerId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只有接单方可以提交完成");
        }
        if (order.getOrderStatus() != OrderStatus.ACCEPTED || task.getBusinessStatus() != TaskStatus.IN_PROGRESS) {
            throw new BusinessException(ErrorCode.ORDER_STATE_CONFLICT);
        }

        TaskStateTransition transition = taskStateHandlerFactory.getHandler(TaskStatus.IN_PROGRESS)
                .validateAndNext(ActionType.SUBMIT_COMPLETION, new TaskStateContext(task, order, providerId));
        order.submitCompletion();
        orderRepository.update(order);
        changeTaskStatus(task, transition.nextTaskStatus());
        taskRepository.update(task);

        AtomicInteger sortNo = new AtomicInteger(1);
        List<CompletionProof> proofs = request.proofs().stream()
                .map(proof -> CompletionProof.builder()
                        .orderId(orderId)
                        .providerId(providerId)
                        .proofType(proof.proofType())
                        .storageUrl(proof.storageUrl())
                        .contentText(proof.contentText())
                        .sortNo(sortNo.getAndIncrement())
                        .build())
                .toList();
        completionProofRepository.insertBatch(proofs);
        insertLog(task, orderId, TaskStatus.IN_PROGRESS, transition.nextTaskStatus(), ActionType.SUBMIT_COMPLETION, providerId, Role.USER, request.remark());
        notificationService.createNotification(NotificationEvent.builder()
                .type(NotificationType.COMPLETION_SUBMITTED)
                .receiverId(task.getRequesterId())
                .senderId(providerId)
                .relatedType(RelatedResourceType.ORDER)
                .relatedId(orderId)
                .build());
        return toOrderDetail(order, task);
    }

    @Override
    @Transactional
    public OrderDetailResponse confirmCompletion(Long orderId, ConfirmCompletionRequest request, Long requesterId) {
        ActionType action = Boolean.TRUE.equals(request.approved()) ? ActionType.CONFIRM_COMPLETION : ActionType.RAISE_DISPUTE;
        TaskOrder order = loadOrder(orderId);
        Task task = loadTaskForUpdate(order.getTaskId());
        if (!task.getRequesterId().equals(requesterId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只有发布者可以确认完成");
        }
        if (order.getOrderStatus() != OrderStatus.PENDING_CONFIRM || task.getBusinessStatus() != TaskStatus.PENDING_CONFIRM) {
            throw new BusinessException(ErrorCode.ORDER_STATE_CONFLICT);
        }

        TaskStateTransition transition = taskStateHandlerFactory.getHandler(TaskStatus.PENDING_CONFIRM)
                .validateAndNext(action, new TaskStateContext(task, order, requesterId));
        if (Boolean.TRUE.equals(request.approved())) {
            order.confirmCompletion();
        } else {
            order.raiseDispute(request.disputeReason());
        }
        orderRepository.update(order);
        changeTaskStatus(task, transition.nextTaskStatus());
        taskRepository.update(task);
        if (Boolean.TRUE.equals(request.approved())) {
            increaseCompletedTaskCount(task.getRequesterId());
            increaseCompletedTaskCount(order.getProviderId());
        }
        insertLog(task, orderId, TaskStatus.PENDING_CONFIRM, transition.nextTaskStatus(), action, requesterId, Role.USER, request.remark());
        notificationService.createNotification(NotificationEvent.builder()
                .type(NotificationType.COMPLETION_SUBMITTED)
                .receiverId(order.getProviderId())
                .senderId(requesterId)
                .relatedType(RelatedResourceType.ORDER)
                .relatedId(orderId)
                .title(Boolean.TRUE.equals(request.approved()) ? "任务已确认完成" : "任务进入争议")
                .content(Boolean.TRUE.equals(request.approved()) ? "需求方已确认任务完成" : "需求方对完成结果提出争议")
                .build());
        return toOrderDetail(order, task);
    }

    private Task loadTaskForUpdate(Long taskId) {
        Task task = taskRepository.lockAndFindById(taskId);
        if (task == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "任务不存在");
        }
        return task;
    }

    private Task loadTask(Long taskId) {
        Task task = taskRepository.findById(taskId);
        if (task == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "任务不存在");
        }
        return task;
    }

    private TaskOrder loadOrder(Long orderId) {
        TaskOrder order = orderRepository.findById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "订单不存在");
        }
        return order;
    }

    private void ensureParticipant(Task task, TaskOrder order, Long userId) {
        if (!task.getRequesterId().equals(userId) && !order.getProviderId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只能查看相关订单");
        }
    }

    private void changeTaskStatus(Task task, TaskStatus nextStatus) {
        task.changeStatus(nextStatus);
    }

    private void increaseCompletedTaskCount(Long userId) {
        User user = userRepository.findById(userId);
        if (user == null) {
            return;
        }
        user.increaseCompletedTaskCount();
        userRepository.update(user);
    }

    private void penalizeProvider(Long providerId) {
        User provider = userRepository.findById(providerId);
        if (provider == null) {
            return;
        }
        provider.updateCredit(PROVIDER_FAULT_CREDIT_PENALTY);
        userRepository.update(provider);
    }

    private AdminDisputeSummaryResponse toAdminDisputeSummary(AdminDisputeRowResponse row) {
        return new AdminDisputeSummaryResponse(
                row.orderId(),
                row.taskId(),
                row.taskTitle(),
                row.reward(),
                row.taskStatus(),
                row.orderStatus(),
                row.requesterId(),
                row.requesterNickname(),
                row.providerId(),
                row.providerNickname(),
                row.disputeReason(),
                row.updatedAt(),
                completionProofRepository.findByOrderId(row.orderId()).stream()
                        .map(proof -> new CompletionProofResponse(proof.getProofType(), proof.getStorageUrl(), proof.getContentText()))
                        .toList()
        );
    }

    private void notifyDisputeResolution(Task task, TaskOrder order, AdminDisputeHandleRequest request, Long adminId) {
        if (request.providerAtFault()) {
            notificationService.createNotification(NotificationEvent.builder()
                    .type(NotificationType.DISPUTE_RESOLVED)
                    .receiverId(order.getProviderId())
                    .senderId(adminId)
                    .relatedType(RelatedResourceType.ORDER)
                    .relatedId(order.getId())
                    .title("争议处理结果：接单者责任成立")
                    .content("管理员判定本次订单未完成，你将无法获得报酬，且信誉分已被扣减。处理说明：" + request.resolution())
                    .build());
            notificationService.createNotification(NotificationEvent.builder()
                    .type(NotificationType.DISPUTE_RESOLVED)
                    .receiverId(task.getRequesterId())
                    .senderId(adminId)
                    .relatedType(RelatedResourceType.ORDER)
                    .relatedId(order.getId())
                    .title("争议处理结果：接单者已被处罚")
                    .content("管理员已认定接单者存在责任并完成处罚，请重新发布任务。处理说明：" + request.resolution())
                    .build());
        } else {
            notificationService.createNotification(NotificationEvent.builder()
                    .type(NotificationType.DISPUTE_RESOLVED)
                    .receiverId(task.getRequesterId())
                    .senderId(adminId)
                    .relatedType(RelatedResourceType.ORDER)
                    .relatedId(order.getId())
                    .title("争议处理结果：争议已驳回")
                    .content("管理员认为接单者已完成任务，本次争议已驳回。处理说明：" + request.resolution())
                    .build());
            notificationService.createNotification(NotificationEvent.builder()
                    .type(NotificationType.DISPUTE_RESOLVED)
                    .receiverId(order.getProviderId())
                    .senderId(adminId)
                    .relatedType(RelatedResourceType.ORDER)
                    .relatedId(order.getId())
                    .title("争议处理结果：任务完成有效")
                    .content("管理员已确认你确实完成了任务，本订单已完成。处理说明：" + request.resolution())
                    .build());
        }
    }

    private void ensureAdmin(Long adminId) {
        User admin = userRepository.findById(adminId);
        if (admin == null || admin.getRole() != Role.ADMIN) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只有管理员可以执行该操作");
        }
    }

    private void insertLog(Task task, Long orderId, TaskStatus fromStatus, TaskStatus toStatus, ActionType action, Long operatorId, Role operatorRole, String remark) {
        statusLogRepository.insert(TaskStatusLog.builder()
                .taskId(task.getId())
                .orderId(orderId)
                .fromStatus(fromStatus)
                .toStatus(toStatus)
                .actionType(action)
                .operatorId(operatorId)
                .operatorRole(operatorRole)
                .actionRemark(remark)
                .build());
    }

    private OrderDetailResponse toOrderDetail(TaskOrder order, Task task) {
        List<CompletionProofResponse> proofResponses = completionProofRepository.findByOrderId(order.getId()).stream()
                .map(proof -> new CompletionProofResponse(proof.getProofType(), proof.getStorageUrl(), proof.getContentText()))
                .toList();
        List<TaskStatusLogResponse> logResponses = statusLogRepository.findByOrderId(order.getId()).stream()
                .map(log -> new TaskStatusLogResponse(log.getFromStatus(), log.getToStatus(), log.getActionType(), log.getCreatedAt()))
                .toList();
        return new OrderDetailResponse(
                order.getId(),
                task.getId(),
                task.getRequesterId(),
                order.getProviderId(),
                order.getOrderStatus(),
                task.getBusinessStatus(),
                proofResponses,
                logResponses
        );
    }
}
