package com.campushub.backend.service.impl;

import com.campushub.backend.common.BusinessException;
import com.campushub.backend.common.ErrorCode;
import com.campushub.backend.common.PageResponse;
import com.campushub.backend.common.enums.NotificationType;
import com.campushub.backend.common.enums.RelatedResourceType;
import com.campushub.backend.common.enums.Role;
import com.campushub.backend.design.NotificationEvent;
import com.campushub.backend.domain.Report;
import com.campushub.backend.domain.User;
import com.campushub.backend.dto.AdminDisputeHandleRequest;
import com.campushub.backend.dto.AdminDisputeQuery;
import com.campushub.backend.dto.AdminReportQuery;
import com.campushub.backend.dto.AdminTaskAuditRequest;
import com.campushub.backend.dto.AdminTaskQuery;
import com.campushub.backend.dto.HandleReportRequest;
import com.campushub.backend.mapper.ReportRepository;
import com.campushub.backend.mapper.UserRepository;
import com.campushub.backend.service.AdminService;
import com.campushub.backend.service.NotificationService;
import com.campushub.backend.service.OrderService;
import com.campushub.backend.service.TaskService;
import com.campushub.backend.vo.AdminDisputeSummaryResponse;
import com.campushub.backend.vo.AdminReportSummaryResponse;
import com.campushub.backend.vo.AdminTaskSummaryResponse;
import com.campushub.backend.vo.ReportResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final TaskService taskService;
    private final OrderService orderService;
    private final ReportRepository reportRepository;
    private final NotificationService notificationService;

    @Override
    public PageResponse<AdminTaskSummaryResponse> listTasks(AdminTaskQuery query, Long adminId) {
        ensureAdmin(adminId);
        return taskService.listAdminTasks(query, adminId);
    }

    @Override
    public void auditTask(Long taskId, AdminTaskAuditRequest request, Long adminId) {
        ensureAdmin(adminId);
        taskService.auditTask(taskId, request, adminId);
    }

    @Override
    public PageResponse<AdminDisputeSummaryResponse> listDisputes(AdminDisputeQuery query, Long adminId) {
        ensureAdmin(adminId);
        return orderService.listAdminDisputes(query, adminId);
    }

    @Override
    public void resolveDispute(Long orderId, AdminDisputeHandleRequest request, Long adminId) {
        ensureAdmin(adminId);
        orderService.resolveDispute(orderId, request, adminId);
    }

    @Override
    public PageResponse<AdminReportSummaryResponse> listReports(AdminReportQuery query, Long adminId) {
        ensureAdmin(adminId);
        long total = reportRepository.countAdminReportPage(query);
        if (total == 0) {
          return PageResponse.empty(query.getPageNum(), query.getPageSize());
        }
        return new PageResponse<>(
                total,
                query.getPageNum(),
                query.getPageSize(),
                reportRepository.findAdminReportPage(query)
        );
    }

    @Override
    @Transactional
    public ReportResponse handleReport(Long reportId, HandleReportRequest request, Long adminId) {
        ensureAdmin(adminId);
        Report report = reportRepository.findById(reportId);
        if (report == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "举报不存在");
        }
        report.handle(request.reportStatus(), adminId, request.handleResult());
        reportRepository.update(report);
        notificationService.createNotification(NotificationEvent.builder()
                .type(NotificationType.REPORT_HANDLED)
                .receiverId(report.getReporterId())
                .senderId(adminId)
                .relatedType(RelatedResourceType.REPORT)
                .relatedId(report.getId())
                .content(request.handleResult())
                .build());
        return ReportServiceImpl.toResponse(report);
    }

    private void ensureAdmin(Long adminId) {
        User admin = userRepository.findById(adminId);
        if (admin == null || admin.getRole() != Role.ADMIN) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只有管理员可以执行该操作");
        }
    }
}
