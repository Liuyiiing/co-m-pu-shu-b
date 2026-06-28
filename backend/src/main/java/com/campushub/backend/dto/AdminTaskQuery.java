package com.campushub.backend.dto;

import com.campushub.backend.common.enums.AuditStatus;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class AdminTaskQuery {

    private AuditStatus auditStatus;
    private String keyword;

    @Min(value = 1, message = "pageNum 不能小于 1")
    private int pageNum = 1;

    @Min(value = 1, message = "pageSize 不能小于 1")
    private int pageSize = 10;

    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
