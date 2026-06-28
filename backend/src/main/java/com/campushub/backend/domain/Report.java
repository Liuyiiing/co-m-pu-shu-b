package com.campushub.backend.domain;

import com.campushub.backend.common.enums.ReportStatus;
import com.campushub.backend.common.enums.ReportTargetType;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Report {

    private Long id;
    private Long reporterId;
    private ReportTargetType targetType;
    private Long targetId;
    private String reasonType;
    private String reasonDetail;
    private ReportStatus reportStatus;
    private Long handlerId;
    private String handleResult;
    private LocalDateTime handledAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public void handle(ReportStatus nextStatus, Long adminId, String result) {
        this.reportStatus = nextStatus;
        this.handlerId = adminId;
        this.handleResult = result;
        this.handledAt = LocalDateTime.now();
    }
}
