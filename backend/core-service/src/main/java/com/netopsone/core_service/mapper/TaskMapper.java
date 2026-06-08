package com.netopsone.core_service.mapper;

import com.netopsone.core_service.dto.response.TaskResponse;
import com.netopsone.core_service.model.Task;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {
    public TaskResponse toResponse(Task task) {
        if (task == null) return null;
        return TaskResponse.builder()
                .taskId(task.getTaskId())
                .userId(task.getUserId())
                .relatedEntityId(task.getRelatedEntityId())
                .description(task.getDescription())
                .dueDate(task.getDueDate())
                .status(task.getStatus().name())
                .build();
    }
}
