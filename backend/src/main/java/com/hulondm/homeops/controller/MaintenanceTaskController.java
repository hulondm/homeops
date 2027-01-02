package com.hulondm.homeops.controller;

import com.hulondm.homeops.dto.CompletedTaskRequest;
import com.hulondm.homeops.dto.CompletedTaskResponse;
import com.hulondm.homeops.dto.MaintenanceTaskRequest;
import com.hulondm.homeops.dto.MaintenanceTaskResponse;
import com.hulondm.homeops.enums.Category;
import com.hulondm.homeops.enums.TaskStatus;
import com.hulondm.homeops.service.MaintenanceTaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class MaintenanceTaskController {

    private final MaintenanceTaskService maintenanceTaskService;

    public MaintenanceTaskController(MaintenanceTaskService maintenanceTaskService) {
        this.maintenanceTaskService = maintenanceTaskService;
    }

    @PostMapping
    public ResponseEntity<MaintenanceTaskResponse> createTask(@Valid @RequestBody MaintenanceTaskRequest request) {
        MaintenanceTaskResponse response = maintenanceTaskService.createTask(request);
        URI uri = URI.create("/api/tasks/" + response.id());
        return ResponseEntity.created(uri).body(response);
    }

    @GetMapping
    public ResponseEntity<List<MaintenanceTaskResponse>> getAllTasks(
            @RequestParam(name = "category", required = false)
            Category category,
            @RequestParam(name = "status", required = false)
            TaskStatus status
            ) {
        return ResponseEntity.ok(maintenanceTaskService.getAllTasks(category, status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MaintenanceTaskResponse> getTaskById(@PathVariable("id") Long id) {
        MaintenanceTaskResponse response = maintenanceTaskService.getTaskById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MaintenanceTaskResponse> updateTask(@PathVariable("id") Long id,
                                                              @Valid @RequestBody MaintenanceTaskRequest request) {
        MaintenanceTaskResponse response = maintenanceTaskService.updateTask(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable("id") Long id) {
        maintenanceTaskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/completions")
    public ResponseEntity<CompletedTaskResponse> completeTask(@PathVariable("id") Long id,
                                                              @Valid @RequestBody CompletedTaskRequest request) {
        CompletedTaskResponse response = maintenanceTaskService.completeTask(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}/completions")
    public ResponseEntity<List<CompletedTaskResponse>> getCompletionHistory(@PathVariable("id") Long id) {
        return ResponseEntity.ok(maintenanceTaskService.getCompletionHistory(id));
    }
}
