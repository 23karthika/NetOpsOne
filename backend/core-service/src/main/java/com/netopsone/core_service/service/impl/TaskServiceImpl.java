package com.netopsone.core_service.service.impl;

import com.netopsone.core_service.dto.request.TaskRequest;
import com.netopsone.core_service.dto.response.TaskResponse;
import com.netopsone.core_service.exception.ResourceNotFoundException;
import com.netopsone.core_service.mapper.TaskMapper;
import com.netopsone.core_service.model.Task;
import com.netopsone.core_service.repository.TaskRepository;
import com.netopsone.core_service.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    @Override
    @Transactional
    public TaskResponse createTask(TaskRequest request) {
        Task.Status status = request.getStatus() != null
                ? Task.Status.valueOf(request.getStatus().toUpperCase())
                : Task.Status.PENDING;

        Task task = Task.builder()
                .userId(request.getUserId())
                .relatedEntityId(request.getRelatedEntityId())
                .description(request.getDescription())
                .dueDate(request.getDueDate())
                .status(status)
                .build();
        return taskMapper.toResponse(taskRepository.save(task));
    }

    @Override
    public List<TaskResponse> getTasksByUser(Integer userId) {
        return taskRepository.findByUserId(userId).stream()
                .map(taskMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<TaskResponse> getPendingTasksByUser(Integer userId) {
        return taskRepository.findByUserIdAndStatus(userId, Task.Status.PENDING).stream()
                .map(taskMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public TaskResponse updateTaskStatus(Long taskId, String status) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
        task.setStatus(Task.Status.valueOf(status.toUpperCase()));
        return taskMapper.toResponse(taskRepository.save(task));
    }
}
