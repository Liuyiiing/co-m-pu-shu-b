package com.campushub.backend.controller;

import com.campushub.backend.common.ApiResponse;
import com.campushub.backend.common.PageResponse;
import com.campushub.backend.dto.CreateTaskRequest;
import com.campushub.backend.dto.TaskQueryRequest;
import com.campushub.backend.security.AuthenticatedUser;
import com.campushub.backend.security.CurrentUser;
import com.campushub.backend.service.TaskService;
import com.campushub.backend.vo.CreateTaskResponse;
import com.campushub.backend.vo.TaskDetailResponse;
import com.campushub.backend.vo.TaskSummaryResponse;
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
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ApiResponse<CreateTaskResponse> createTask(
            @Valid @RequestBody CreateTaskRequest request,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        return ApiResponse.success(taskService.createTask(request, currentUser.userId()));
    }

    @GetMapping
    public ApiResponse<PageResponse<TaskSummaryResponse>> listTasks(@Valid @ModelAttribute TaskQueryRequest query) {
        return ApiResponse.success(taskService.listTasks(query));
    }

    @GetMapping("/{taskId}")
    public ApiResponse<TaskDetailResponse> getTaskDetail(@PathVariable Long taskId) {
        return ApiResponse.success(taskService.getTaskDetail(taskId));
    }
}
