package com.campushub.backend.controller;

import com.campushub.backend.common.ApiResponse;
import com.campushub.backend.common.PageResponse;
import com.campushub.backend.dto.AdminDisputeHandleRequest;
import com.campushub.backend.dto.AdminDisputeQuery;
import com.campushub.backend.dto.AdminReportQuery;
import com.campushub.backend.dto.AdminTaskAuditRequest;
import com.campushub.backend.dto.AdminTaskQuery;
import com.campushub.backend.dto.HandleReportRequest;
import com.campushub.backend.security.AuthenticatedUser;
import com.campushub.backend.security.CurrentUser;
import com.campushub.backend.service.AdminService;
import com.campushub.backend.vo.AdminDisputeSummaryResponse;
import com.campushub.backend.vo.AdminReportSummaryResponse;
import com.campushub.backend.vo.AdminTaskSummaryResponse;
import com.campushub.backend.vo.ReportResponse;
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
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/tasks")
    public ApiResponse<PageResponse<AdminTaskSummaryResponse>> listTasks(
            @Valid @ModelAttribute AdminTaskQuery query,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        return ApiResponse.success(adminService.listTasks(query, currentUser.userId()));
    }

    @PostMapping("/tasks/{taskId}/audit")
    public ApiResponse<Void> auditTask(
            @PathVariable Long taskId,
            @Valid @RequestBody AdminTaskAuditRequest request,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        adminService.auditTask(taskId, request, currentUser.userId());
        return ApiResponse.success(null);
    }

    @GetMapping("/disputes")
    public ApiResponse<PageResponse<AdminDisputeSummaryResponse>> listDisputes(
            @Valid @ModelAttribute AdminDisputeQuery query,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        return ApiResponse.success(adminService.listDisputes(query, currentUser.userId()));
    }

    @PostMapping("/disputes/{orderId}/resolve")
    public ApiResponse<Void> resolveDispute(
            @PathVariable Long orderId,
            @Valid @RequestBody AdminDisputeHandleRequest request,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        adminService.resolveDispute(orderId, request, currentUser.userId());
        return ApiResponse.success(null);
    }

    @GetMapping("/reports")
    public ApiResponse<PageResponse<AdminReportSummaryResponse>> listReports(
            @Valid @ModelAttribute AdminReportQuery query,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        return ApiResponse.success(adminService.listReports(query, currentUser.userId()));
    }

    @PostMapping("/reports/{reportId}/handle")
    public ApiResponse<ReportResponse> handleReport(
            @PathVariable Long reportId,
            @Valid @RequestBody HandleReportRequest request,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        return ApiResponse.success(adminService.handleReport(reportId, request, currentUser.userId()));
    }
}
