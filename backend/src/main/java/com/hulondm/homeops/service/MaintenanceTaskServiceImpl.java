package com.hulondm.homeops.service;

import com.hulondm.homeops.dto.CompletedTaskRequest;
import com.hulondm.homeops.dto.CompletedTaskResponse;
import com.hulondm.homeops.dto.MaintenanceTaskRequest;
import com.hulondm.homeops.dto.MaintenanceTaskResponse;
import com.hulondm.homeops.entity.CompletedTask;
import com.hulondm.homeops.entity.MaintenanceTask;
import com.hulondm.homeops.enums.Category;
import com.hulondm.homeops.enums.TaskStatus;
import com.hulondm.homeops.exception.InvalidCompletionDateException;
import com.hulondm.homeops.exception.TaskNotFoundException;
import com.hulondm.homeops.repository.CompletedTaskRepository;
import com.hulondm.homeops.repository.MaintenanceTaskRepository;
import com.hulondm.homeops.util.RecurrenceCalculator;
import com.hulondm.homeops.util.TaskStatusCalculator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Service
public class MaintenanceTaskServiceImpl implements MaintenanceTaskService {

    private final MaintenanceTaskRepository maintenanceTaskRepository;
    private final CompletedTaskRepository completedTaskRepository;
    private final Clock clock;

    @Autowired
    public MaintenanceTaskServiceImpl(
            MaintenanceTaskRepository maintenanceTaskRepository,
            CompletedTaskRepository completedTaskRepository,
            Clock clock
    ) {
        this.maintenanceTaskRepository = maintenanceTaskRepository;
        this.completedTaskRepository = completedTaskRepository;
        this.clock = clock;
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

        return convertTaskToResponse(savedTask, LocalDate.now(clock));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceTaskResponse> getAllTasks(Category category, TaskStatus status) {
        LocalDate today = LocalDate.now(clock);

        Stream<MaintenanceTaskResponse> taskList = maintenanceTaskRepository
                .findAll()
                .stream()
                .filter(task -> category == null || task.getCategory() == category)
                .map(task -> convertTaskToResponse(task, today));

        return taskList.filter(task -> status == null || task.status() == status).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MaintenanceTaskResponse getTaskById(Long id) {
        return convertTaskToResponse(findTaskOrThrow(id), LocalDate.now(clock));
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

        return convertTaskToResponse(updatedTask, LocalDate.now(clock));
    }

    @Override
    @Transactional
    public void deleteTask(Long id) {
        MaintenanceTask task = findTaskOrThrow(id);

        completedTaskRepository.deleteByTask_Id(id);
        completedTaskRepository.flush();

        maintenanceTaskRepository.delete(task);
    }

    @Override
    @Transactional
    public CompletedTaskResponse completeTask(Long id, CompletedTaskRequest request) {
        MaintenanceTask task = findTaskOrThrow(id);

        if (request.completedDate().isAfter(LocalDate.now(clock))) {
            throw new InvalidCompletionDateException("Completion date must not be in the future");
        }

        if (completedTaskRepository.existsByTask_IdAndCompletedDateGreaterThanEqual(id, request.completedDate())) {
            throw new InvalidCompletionDateException("Completed task already exists after " + request.completedDate());
        }

        LocalDate nextDueDate = RecurrenceCalculator.calculateNextDueDate(
                request.completedDate(),
                task.getIntervalValue(),
                task.getIntervalUnit()
        );

        CompletedTask completedTask = new CompletedTask(
                task,
                request.completedDate(),
                request.notes()
        );

        CompletedTask savedCompletedTask = completedTaskRepository.save(completedTask);

        task.setNextDueDate(nextDueDate);
        maintenanceTaskRepository.save(task);

        return convertCompletedTaskToResponse(savedCompletedTask);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompletedTaskResponse> getCompletionHistory(Long id) {
        MaintenanceTask task = findTaskOrThrow(id);
        List<CompletedTask> completedTasks = completedTaskRepository
                .findAllByTask_IdOrderByCompletedDateDescIdDesc(task.getId());
        List<CompletedTaskResponse> completedTaskResponses = new ArrayList<>();

        for (CompletedTask completedTask : completedTasks) {
            completedTaskResponses.add(convertCompletedTaskToResponse(completedTask));
        }

        return completedTaskResponses;
    }

    private MaintenanceTaskResponse convertTaskToResponse(MaintenanceTask task, LocalDate today) {
        return new MaintenanceTaskResponse(
                task.getId(),
                task.getName(),
                task.getDescription(),
                task.getCategory(),
                task.getIntervalValue(),
                task.getIntervalUnit(),
                task.getNextDueDate(),
                task.getCreatedAt(),
                TaskStatusCalculator.calculateStatus(task.getNextDueDate(), today)
        );
    }

    private MaintenanceTask findTaskOrThrow(Long id) {
        return maintenanceTaskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    private CompletedTaskResponse convertCompletedTaskToResponse(CompletedTask completedTask) {
        return new CompletedTaskResponse(
                completedTask.getId(),
                completedTask.getTask().getId(),
                completedTask.getCompletedDate(),
                completedTask.getNotes(),
                completedTask.getCreatedAt()
        );
    }

}
