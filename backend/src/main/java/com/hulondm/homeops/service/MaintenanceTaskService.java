package com.hulondm.homeops.service;

import com.hulondm.homeops.dto.CompletedTaskRequest;
import com.hulondm.homeops.dto.CompletedTaskResponse;
import com.hulondm.homeops.dto.MaintenanceTaskRequest;
import com.hulondm.homeops.dto.MaintenanceTaskResponse;
import com.hulondm.homeops.enums.Category;
import com.hulondm.homeops.enums.TaskStatus;

import java.util.List;

public interface MaintenanceTaskService {

    MaintenanceTaskResponse createTask(MaintenanceTaskRequest request);

    List<MaintenanceTaskResponse> getAllTasks(Category category, TaskStatus status);

    MaintenanceTaskResponse getTaskById(Long id);

    MaintenanceTaskResponse updateTask(Long id, MaintenanceTaskRequest request);

    void deleteTask(Long id);

    CompletedTaskResponse completeTask(Long id, CompletedTaskRequest request);

    List<CompletedTaskResponse> getCompletionHistory(Long id);
}
