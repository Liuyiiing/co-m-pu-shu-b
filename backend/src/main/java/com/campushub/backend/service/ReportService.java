package com.campushub.backend.service;

import com.campushub.backend.dto.CreateReportRequest;
import com.campushub.backend.vo.ReportResponse;

public interface ReportService {

    ReportResponse createReport(CreateReportRequest request, Long reporterId);
}
