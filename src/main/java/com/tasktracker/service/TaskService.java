package com.tasktracker.service;

import com.tasktracker.dto.request.TaskRequest;
import com.tasktracker.dto.response.TaskResponse;
import com.tasktracker.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TaskService {
    TaskResponse createTask(TaskRequest request);
    Page<TaskResponse> getAllTasks(Long projectId, TaskStatus status, Pageable pageable);
    TaskResponse getTaskById(Long id);
    TaskResponse updateTask(Long id, TaskRequest request);
    void deleteTask(Long id);
    Page<TaskResponse> getTasksByProject(Long projectId, Pageable pageable);
}
