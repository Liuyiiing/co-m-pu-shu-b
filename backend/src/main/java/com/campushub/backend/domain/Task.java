package com.campushub.backend.domain;

import com.campushub.backend.common.enums.AuditStatus;
import com.campushub.backend.common.enums.TaskStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Task {

    private Long id;
    private Long requesterId;
    private String title;
    private String description;
    private String category;
    private String location;
    private LocalDateTime expectedTime;
    private BigDecimal reward;
    private TaskStatus businessStatus;
    private AuditStatus auditStatus;
    private Integer viewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean deleted;

    public void publish() {
        this.businessStatus = TaskStatus.OPEN;
        this.auditStatus = this.auditStatus == null ? AuditStatus.PENDING : this.auditStatus;
    }

    public void changeStatus(TaskStatus nextStatus) {
        this.businessStatus = nextStatus;
    }
}
