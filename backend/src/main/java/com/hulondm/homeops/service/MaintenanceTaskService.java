package com.hulondm.homeops.service;

import com.hulondm.homeops.dto.MaintenanceTaskRequest;
import com.hulondm.homeops.dto.MaintenanceTaskResponse;

import java.util.List;

public interface MaintenanceTaskService {

    MaintenanceTaskResponse createTask(MaintenanceTaskRequest request);

    List<MaintenanceTaskResponse> getAllTasks();

    MaintenanceTaskResponse getTaskById(Long id);

    MaintenanceTaskResponse updateTask(Long id, MaintenanceTaskRequest request);

    void deleteTask(Long id);
}
