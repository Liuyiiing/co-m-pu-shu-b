package com.campushub.backend.service;

import com.campushub.backend.common.PageResponse;
import com.campushub.backend.dto.AdminDisputeHandleRequest;
import com.campushub.backend.dto.AdminDisputeQuery;
import com.campushub.backend.dto.AdminReportQuery;
import com.campushub.backend.dto.AdminTaskAuditRequest;
import com.campushub.backend.dto.AdminTaskQuery;
import com.campushub.backend.vo.AdminDisputeSummaryResponse;
import com.campushub.backend.vo.AdminReportSummaryResponse;
import com.campushub.backend.vo.AdminTaskSummaryResponse;
import com.campushub.backend.vo.ReportResponse;

public interface AdminService {

    PageResponse<AdminTaskSummaryResponse> listTasks(AdminTaskQuery query, Long adminId);

    void auditTask(Long taskId, AdminTaskAuditRequest request, Long adminId);

    PageResponse<AdminDisputeSummaryResponse> listDisputes(AdminDisputeQuery query, Long adminId);

    void resolveDispute(Long orderId, AdminDisputeHandleRequest request, Long adminId);

    PageResponse<AdminReportSummaryResponse> listReports(AdminReportQuery query, Long adminId);

    ReportResponse handleReport(Long reportId, com.campushub.backend.dto.HandleReportRequest request, Long adminId);
}
