package com.campushub.backend.controller;

import com.campushub.backend.common.ApiResponse;
import com.campushub.backend.dto.CreateReportRequest;
import com.campushub.backend.security.AuthenticatedUser;
import com.campushub.backend.security.CurrentUser;
import com.campushub.backend.service.ReportService;
import com.campushub.backend.vo.ReportResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping
    public ApiResponse<ReportResponse> createReport(
            @Valid @RequestBody CreateReportRequest request,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        return ApiResponse.success(reportService.createReport(request, currentUser.userId()));
    }
}
