package com.campushub.backend.service.impl;

import com.campushub.backend.common.BusinessException;
import com.campushub.backend.common.ErrorCode;
import com.campushub.backend.common.PageResponse;
import com.campushub.backend.common.enums.AuditStatus;
import com.campushub.backend.common.enums.NotificationType;
import com.campushub.backend.common.enums.RelatedResourceType;
import com.campushub.backend.common.enums.Role;
import com.campushub.backend.common.enums.TaskStatus;
import com.campushub.backend.design.NotificationEvent;
import com.campushub.backend.domain.Task;
import com.campushub.backend.domain.User;
import com.campushub.backend.dto.AdminTaskAuditRequest;
import com.campushub.backend.dto.AdminTaskQuery;
import com.campushub.backend.dto.CreateTaskRequest;
import com.campushub.backend.dto.TaskQueryRequest;
import com.campushub.backend.mapper.TaskRepository;
import com.campushub.backend.mapper.UserRepository;
import com.campushub.backend.service.NotificationService;
import com.campushub.backend.service.TaskService;
import com.campushub.backend.vo.AdminTaskSummaryResponse;
import com.campushub.backend.vo.CreateTaskResponse;
import com.campushub.backend.vo.TaskDetailResponse;
import com.campushub.backend.vo.TaskSummaryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public CreateTaskResponse createTask(CreateTaskRequest request, Long requesterId) {
        User requester = userRepository.findById(requesterId);
        if (requester == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        Task task = Task.builder()
                .requesterId(requesterId)
                .title(request.title())
                .description(request.description())
                .category(request.category())
                .location(request.location())
                .expectedTime(request.expectedTime())
                .reward(request.reward())
                .businessStatus(TaskStatus.PENDING_AUDIT)
                .auditStatus(AuditStatus.PENDING)
                .viewCount(0)
                .deleted(false)
                .build();
        taskRepository.insert(task);
        return new CreateTaskResponse(task.getId(), task.getBusinessStatus());
    }

    @Override
    public PageResponse<TaskSummaryResponse> listTasks(TaskQueryRequest query) {
        long total = taskRepository.countPage(query);
        return new PageResponse<>(
                total,
                query.getPageNum(),
                query.getPageSize(),
                taskRepository.findPage(query).stream()
                        .map(this::toSummary)
                        .toList()
        );
    }

    @Override
    public PageResponse<AdminTaskSummaryResponse> listAdminTasks(AdminTaskQuery query, Long adminId) {
        ensureAdmin(adminId);
        long total = taskRepository.countAdminTaskPage(query);
        if (total == 0) {
            return PageResponse.empty(query.getPageNum(), query.getPageSize());
        }
        return new PageResponse<>(
                total,
                query.getPageNum(),
                query.getPageSize(),
                taskRepository.findAdminTaskPage(query)
        );
    }

    @Override
    @Transactional
    public void auditTask(Long taskId, AdminTaskAuditRequest request, Long adminId) {
        ensureAdmin(adminId);
        Task task = taskRepository.lockAndFindById(taskId);
        if (task == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "任务不存在");
        }
        task.setAuditStatus(request.auditStatus());
        if (request.auditStatus() == AuditStatus.REJECTED) {
            task.setBusinessStatus(TaskStatus.CANCELLED);
        } else if (request.auditStatus() == AuditStatus.APPROVED) {
            task.setBusinessStatus(TaskStatus.OPEN);
        }
        taskRepository.update(task);

        notificationService.createNotification(NotificationEvent.builder()
                .type(NotificationType.TASK_AUDITED)
                .receiverId(task.getRequesterId())
                .senderId(adminId)
                .relatedType(RelatedResourceType.TASK)
                .relatedId(taskId)
                .title(request.auditStatus() == AuditStatus.APPROVED ? "任务已审核通过" : "任务审核未通过")
                .content(request.remark() == null || request.remark().isBlank()
                        ? (request.auditStatus() == AuditStatus.APPROVED ? "你的任务已进入可发布状态" : "请根据审核意见调整后重新发布")
                        : request.remark())
                .build());
    }

    @Override
    public TaskDetailResponse getTaskDetail(Long taskId) {
        Task task = taskRepository.findById(taskId);
        if (task == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "任务不存在");
        }
        return new TaskDetailResponse(
                task.getId(),
                task.getRequesterId(),
                task.getTitle(),
                task.getDescription(),
                task.getCategory(),
                task.getLocation(),
                task.getExpectedTime(),
                task.getReward(),
                task.getBusinessStatus(),
                task.getAuditStatus()
        );
    }

    private TaskSummaryResponse toSummary(Task task) {
        User requester = userRepository.findById(task.getRequesterId());
        String requesterNickname = requester == null ? "未知用户" : requester.getNickname();
        return new TaskSummaryResponse(
                task.getId(),
                task.getTitle(),
                task.getCategory(),
                task.getReward(),
                task.getBusinessStatus(),
                requesterNickname
        );
    }

    private void ensureAdmin(Long adminId) {
        User admin = userRepository.findById(adminId);
        if (admin == null || admin.getRole() != Role.ADMIN) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只有管理员可以执行该操作");
        }
    }
}
