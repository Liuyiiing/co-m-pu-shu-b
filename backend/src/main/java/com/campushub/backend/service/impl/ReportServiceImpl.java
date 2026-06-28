package com.campushub.backend.service.impl;

import com.campushub.backend.common.enums.ReportStatus;
import com.campushub.backend.domain.Report;
import com.campushub.backend.dto.CreateReportRequest;
import com.campushub.backend.mapper.ReportRepository;
import com.campushub.backend.service.ReportService;
import com.campushub.backend.vo.ReportResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ReportRepository reportRepository;

    @Override
    @Transactional
    public ReportResponse createReport(CreateReportRequest request, Long reporterId) {
        Report report = Report.builder()
                .reporterId(reporterId)
                .targetType(request.targetType())
                .targetId(request.targetId())
                .reasonType(request.reasonType())
                .reasonDetail(request.reasonDetail())
                .reportStatus(ReportStatus.PENDING)
                .build();
        reportRepository.insert(report);
        return toResponse(report);
    }

    public static ReportResponse toResponse(Report report) {
        return new ReportResponse(
                report.getId(),
                report.getTargetType(),
                report.getTargetId(),
                report.getReportStatus(),
                report.getHandleResult()
        );
    }
}
