package com.hulondm.homeops.service;

import com.hulondm.homeops.dto.MaintenanceTaskRequest;
import com.hulondm.homeops.dto.MaintenanceTaskResponse;
import com.hulondm.homeops.entity.MaintenanceTask;
import com.hulondm.homeops.enums.Category;
import com.hulondm.homeops.enums.IntervalUnit;
import com.hulondm.homeops.exception.TaskNotFoundException;
import com.hulondm.homeops.repository.CompletedTaskRepository;
import com.hulondm.homeops.repository.MaintenanceTaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MaintenanceTaskServiceTest {

    @Mock
    MaintenanceTaskRepository maintenanceTaskRepository;

    @Mock
    CompletedTaskRepository completedTaskRepository;

    @InjectMocks
    MaintenanceTaskServiceImpl maintenanceTaskService;

    private MaintenanceTask task;
    private MaintenanceTaskRequest request;

    @BeforeEach
    void setUp() {
        task = new MaintenanceTask(
                "Replace HVAC filter",
                "Replace existing filter",
                Category.HVAC,
                3,
                IntervalUnit.MONTHS,
                LocalDate.of(2027, 1, 15)
        );
        ReflectionTestUtils.setField(task, "id", 1L);
        ReflectionTestUtils.setField(task, "createdAt", Instant.parse("2026-12-19T12:00:00Z"));

        request = new MaintenanceTaskRequest(
                "Replace HVAC filter",
                "Replace existing filter",
                Category.HVAC,
                3,
                IntervalUnit.MONTHS,
                LocalDate.of(2027, 1, 15)
        );
    }

    @Test
    void getTaskById_shouldReturnTask_whenTaskExists() {
        when(maintenanceTaskRepository.findById(1L)).thenReturn(Optional.of(task));

        MaintenanceTaskResponse response = maintenanceTaskService.getTaskById(1L);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Replace HVAC filter", response.name());
        assertEquals("Replace existing filter", response.description());
        assertEquals(Category.HVAC, response.category());
        assertEquals(3, response.intervalValue());
        assertEquals(IntervalUnit.MONTHS, response.intervalUnit());
        assertEquals(LocalDate.of(2027, 1, 15), response.nextDueDate());
        assertEquals(Instant.parse("2026-12-19T12:00:00Z"), response.createdAt());

        verify(maintenanceTaskRepository).findById(1L);
    }

    @Test
    void getTaskById_shouldThrowException_whenTaskDoesNotExist() {
        when(maintenanceTaskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> maintenanceTaskService.getTaskById(999L));
    }

    @Test
    void createTask_shouldSaveTaskAndReturnResponse() {
        when(maintenanceTaskRepository.save(any(MaintenanceTask.class))).thenReturn(task);
        ArgumentCaptor<MaintenanceTask> captor = ArgumentCaptor.forClass(MaintenanceTask.class);

        MaintenanceTaskResponse response = maintenanceTaskService.createTask(request);

        verify(maintenanceTaskRepository).save(captor.capture());
        MaintenanceTask capturedTask = captor.getValue();

        assertEquals(request.name(), capturedTask.getName());
        assertEquals(request.description(), capturedTask.getDescription());
        assertEquals(request.category(), capturedTask.getCategory());
        assertEquals(request.intervalValue(), capturedTask.getIntervalValue());
        assertEquals(request.intervalUnit(), capturedTask.getIntervalUnit());
        assertEquals(request.nextDueDate(), capturedTask.getNextDueDate());

        assertNotNull(response);
        assertEquals(task.getId(), response.id());
        assertEquals(task.getName(), response.name());
        assertEquals(task.getDescription(), response.description());
        assertEquals(task.getCategory(), response.category());
        assertEquals(task.getIntervalValue(), response.intervalValue());
        assertEquals(task.getIntervalUnit(), response.intervalUnit());
        assertEquals(task.getNextDueDate(), response.nextDueDate());
        assertEquals(task.getCreatedAt(), response.createdAt());
    }

    @Test
    void getAllTasks_shouldReturnTasks_whenTasksExist() {
        MaintenanceTask task2 = new MaintenanceTask(
                "Change oil",
                "Change car oil",
                Category.AUTOMOTIVE,
                5,
                IntervalUnit.MONTHS,
                LocalDate.of(2027, 5, 15)
        );
        ReflectionTestUtils.setField(task2, "id", 2L);
        ReflectionTestUtils.setField(task2, "createdAt", Instant.parse("2026-12-20T12:00:00Z"));
        List<MaintenanceTask> taskList = List.of(task, task2);

        when(maintenanceTaskRepository.findAll()).thenReturn(taskList);

        List<MaintenanceTaskResponse> responseList = maintenanceTaskService.getAllTasks();

        assertEquals(2, responseList.size());
        assertEquals(1L, responseList.get(0).id());
        assertEquals("Replace HVAC filter", responseList.get(0).name());
        assertEquals(2L, responseList.get(1).id());
        assertEquals("Change oil", responseList.get(1).name());

        verify(maintenanceTaskRepository).findAll();
    }

    @Test
    void getAllTasks_shouldReturnEmptyList_whenNoTasksExist() {
        when(maintenanceTaskRepository.findAll()).thenReturn(List.of());

        List<MaintenanceTaskResponse> response = maintenanceTaskService.getAllTasks();

        assertTrue(response.isEmpty());

        verify(maintenanceTaskRepository).findAll();
    }

    @Test
    void updateTask_shouldUpdateTask_whenTaskExists() {
        MaintenanceTaskRequest updateRequest =
                new MaintenanceTaskRequest(
                        "Replace refrigerator water filter",
                        "Install a new water filter",
                        Category.APPLIANCES,
                        6,
                        IntervalUnit.WEEKS,
                        LocalDate.of(2027, 2, 15)
                );

        Long originalId = task.getId();
        Instant originalCreatedAt = task.getCreatedAt();

        when(maintenanceTaskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        when(maintenanceTaskRepository.save(any(MaintenanceTask.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MaintenanceTaskResponse response =
                maintenanceTaskService.updateTask(1L, updateRequest);

        assertEquals(updateRequest.name(), task.getName());
        assertEquals(updateRequest.description(), task.getDescription());
        assertEquals(updateRequest.category(), task.getCategory());
        assertEquals(updateRequest.intervalValue(), task.getIntervalValue());
        assertEquals(updateRequest.intervalUnit(), task.getIntervalUnit());
        assertEquals(updateRequest.nextDueDate(), task.getNextDueDate());

        assertEquals(updateRequest.name(), response.name());
        assertEquals(updateRequest.description(), response.description());
        assertEquals(updateRequest.category(), response.category());
        assertEquals(updateRequest.intervalValue(), response.intervalValue());
        assertEquals(updateRequest.intervalUnit(), response.intervalUnit());
        assertEquals(updateRequest.nextDueDate(), response.nextDueDate());

        assertEquals(originalId, response.id());
        assertEquals(originalCreatedAt, response.createdAt());

        verify(maintenanceTaskRepository).findById(1L);
        verify(maintenanceTaskRepository).save(task);
    }

    @Test
    void updateTask_shouldThrowException_whenTaskDoesNotExist() {
        when(maintenanceTaskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> maintenanceTaskService.updateTask(999L, request));

        verify(maintenanceTaskRepository).findById(999L);
        verify(maintenanceTaskRepository, never()).save(any(MaintenanceTask.class));
    }

    @Test
    void deleteTask_shouldDeleteCompletionsBeforeTask() {
        when(maintenanceTaskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        maintenanceTaskService.deleteTask(1L);

        InOrder inOrder = inOrder(
                completedTaskRepository,
                maintenanceTaskRepository
        );

        inOrder.verify(maintenanceTaskRepository).findById(1L);
        inOrder.verify(completedTaskRepository).deleteByTask_Id(1L);
        inOrder.verify(completedTaskRepository).flush();
        inOrder.verify(maintenanceTaskRepository).delete(task);
    }

    @Test
    void deleteTask_shouldThrowException_whenTaskDoesNotExist() {
        when(maintenanceTaskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> maintenanceTaskService.deleteTask(999L));

        verify(maintenanceTaskRepository).findById(999L);
        verify(maintenanceTaskRepository, never()).delete(any(MaintenanceTask.class));
        verifyNoInteractions(completedTaskRepository);
    }

    @Test
    void deleteTask_shouldNotDeleteTask_whenCompletionDeletionFails() {
        when(maintenanceTaskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        doThrow(new IllegalStateException("Deletion failed"))
                .when(completedTaskRepository)
                .deleteByTask_Id(1L);

        assertThrows(
                IllegalStateException.class,
                () -> maintenanceTaskService.deleteTask(1L)
        );

        verify(maintenanceTaskRepository, never())
                .delete(any(MaintenanceTask.class));
    }
}
