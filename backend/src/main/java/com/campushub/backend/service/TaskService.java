package com.campushub.backend.service;

import com.campushub.backend.common.PageResponse;
import com.campushub.backend.dto.AdminTaskAuditRequest;
import com.campushub.backend.dto.AdminTaskQuery;
import com.campushub.backend.dto.CreateTaskRequest;
import com.campushub.backend.dto.TaskQueryRequest;
import com.campushub.backend.vo.AdminTaskSummaryResponse;
import com.campushub.backend.vo.CreateTaskResponse;
import com.campushub.backend.vo.TaskDetailResponse;
import com.campushub.backend.vo.TaskSummaryResponse;

public interface TaskService {

    CreateTaskResponse createTask(CreateTaskRequest request, Long requesterId);

    PageResponse<TaskSummaryResponse> listTasks(TaskQueryRequest query);

    PageResponse<AdminTaskSummaryResponse> listAdminTasks(AdminTaskQuery query, Long adminId);

    void auditTask(Long taskId, AdminTaskAuditRequest request, Long adminId);

    TaskDetailResponse getTaskDetail(Long taskId);
}
