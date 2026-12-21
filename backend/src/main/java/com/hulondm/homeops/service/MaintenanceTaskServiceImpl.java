package com.hulondm.homeops.service;

import com.hulondm.homeops.dto.MaintenanceTaskRequest;
import com.hulondm.homeops.dto.MaintenanceTaskResponse;
import com.hulondm.homeops.entity.MaintenanceTask;
import com.hulondm.homeops.exception.TaskNotFoundException;
import com.hulondm.homeops.repository.CompletedTaskRepository;
import com.hulondm.homeops.repository.MaintenanceTaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class MaintenanceTaskServiceImpl implements MaintenanceTaskService {

    private final MaintenanceTaskRepository maintenanceTaskRepository;
    private final CompletedTaskRepository completedTaskRepository;

    @Autowired
    public MaintenanceTaskServiceImpl(MaintenanceTaskRepository maintenanceTaskRepository, CompletedTaskRepository completedTaskRepository) {
        this.maintenanceTaskRepository = maintenanceTaskRepository;
        this.completedTaskRepository = completedTaskRepository;
    }

    @Override
    @Transactional
    public MaintenanceTaskResponse createTask(MaintenanceTaskRequest request) {
        MaintenanceTask task = new MaintenanceTask(
                request.name(),
                request.description(),
                request.category(),
                request.intervalValue(),
                request.intervalUnit(),
                request.nextDueDate()
        );

        MaintenanceTask savedTask = maintenanceTaskRepository.save(task);

        return convertToResponse(savedTask);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceTaskResponse> getAllTasks() {
        List<MaintenanceTask> taskList = maintenanceTaskRepository.findAll();
        List<MaintenanceTaskResponse> responseList = new ArrayList<>();

        for (MaintenanceTask task : taskList) {
            responseList.add(convertToResponse(task));
        }

        return responseList;
    }

    @Override
    @Transactional(readOnly = true)
    public MaintenanceTaskResponse getTaskById(Long id) {
        return convertToResponse(findTaskOrThrow(id));
    }

    @Override
    @Transactional
    public MaintenanceTaskResponse updateTask(Long id, MaintenanceTaskRequest request) {
        MaintenanceTask task = findTaskOrThrow(id);

        task.setCategory(request.category());
        task.setDescription(request.description());
        task.setIntervalUnit(request.intervalUnit());
        task.setIntervalValue(request.intervalValue());
        task.setName(request.name());
        task.setNextDueDate(request.nextDueDate());

        MaintenanceTask updatedTask = maintenanceTaskRepository.save(task);

        return convertToResponse(updatedTask);
    }

    @Override
    @Transactional
    public void deleteTask(Long id) {
        MaintenanceTask task = findTaskOrThrow(id);

        completedTaskRepository.deleteByTask_Id(id);
        completedTaskRepository.flush();

        maintenanceTaskRepository.delete(task);
    }

    private MaintenanceTaskResponse convertToResponse(MaintenanceTask task) {
        return new MaintenanceTaskResponse(
                task.getId(),
                task.getName(),
                task.getDescription(),
                task.getCategory(),
                task.getIntervalValue(),
                task.getIntervalUnit(),
                task.getNextDueDate(),
                task.getCreatedAt()
        );
    }

    private MaintenanceTask findTaskOrThrow(Long id) {
        return maintenanceTaskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

}
