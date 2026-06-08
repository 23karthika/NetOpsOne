package com.netopsone.core_service.service;

import com.netopsone.core_service.dto.request.TaskRequest;
import com.netopsone.core_service.dto.response.TaskResponse;
import java.util.List;

public interface TaskService {
    TaskResponse createTask(TaskRequest request);
    List<TaskResponse> getTasksByUser(Integer userId);
    List<TaskResponse> getPendingTasksByUser(Integer userId);
    TaskResponse updateTaskStatus(Long taskId, String status);
}
