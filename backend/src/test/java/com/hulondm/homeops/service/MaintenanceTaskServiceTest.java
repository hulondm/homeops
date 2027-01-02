package com.hulondm.homeops.service;

import com.hulondm.homeops.dto.CompletedTaskRequest;
import com.hulondm.homeops.dto.CompletedTaskResponse;
import com.hulondm.homeops.dto.MaintenanceTaskRequest;
import com.hulondm.homeops.dto.MaintenanceTaskResponse;
import com.hulondm.homeops.entity.CompletedTask;
import com.hulondm.homeops.entity.MaintenanceTask;
import com.hulondm.homeops.enums.Category;
import com.hulondm.homeops.enums.IntervalUnit;
import com.hulondm.homeops.enums.TaskStatus;
import com.hulondm.homeops.exception.InvalidCompletionDateException;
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

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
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

    MaintenanceTaskServiceImpl maintenanceTaskService;

    private MaintenanceTask task;
    private MaintenanceTaskRequest request;
    private CompletedTaskRequest completionRequest;

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-29T12:00:00Z"), ZoneOffset.UTC);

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

        completionRequest = new CompletedTaskRequest(
                LocalDate.of(2026, 12, 20),
                "Installed new MERV 11 filter"
        );

        maintenanceTaskService = new MaintenanceTaskServiceImpl(
                maintenanceTaskRepository,
                completedTaskRepository,
                clock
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
        assertEquals(TaskStatus.SCHEDULED, response.status());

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
        assertEquals(TaskStatus.SCHEDULED, response.status());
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

        List<MaintenanceTaskResponse> responseList = maintenanceTaskService.getAllTasks(null, null);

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

        List<MaintenanceTaskResponse> response = maintenanceTaskService.getAllTasks(null, null);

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
                        LocalDate.of(2026, 12, 30)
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
        assertEquals(TaskStatus.UPCOMING, response.status());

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

    @Test
    void completeTask_shouldSaveCompletionAndRescheduleTask() {
        when(maintenanceTaskRepository.findById(1L)).thenReturn(Optional.of(task));

        when(completedTaskRepository
                .existsByTask_IdAndCompletedDateGreaterThanEqual(1L, completionRequest.completedDate()))
                .thenReturn(false);

        when(completedTaskRepository.save(any(CompletedTask.class)))
                .thenAnswer(invocation -> {
                    CompletedTask completion = invocation.getArgument(0);
                    ReflectionTestUtils.setField(completion, "id", 10L);
                    ReflectionTestUtils.setField(completion, "createdAt", Instant.parse("2026-12-20T12:00:00Z"));
                    return completion;
                });

        when(maintenanceTaskRepository.save(any(MaintenanceTask.class))).thenReturn(task);

        CompletedTaskResponse response = maintenanceTaskService.completeTask(1L, completionRequest);

        ArgumentCaptor<CompletedTask> captor = ArgumentCaptor.forClass(CompletedTask.class);
        verify(completedTaskRepository).save(captor.capture());
        CompletedTask capturedCompletion = captor.getValue();

        assertSame(task, capturedCompletion.getTask());
        assertEquals(completionRequest.completedDate(), capturedCompletion.getCompletedDate());
        assertEquals(completionRequest.notes(), capturedCompletion.getNotes());

        assertEquals(LocalDate.of(2027, 3, 20), task.getNextDueDate());

        assertNotNull(response);
        assertEquals(10L, response.id());
        assertEquals(1L, response.taskId());
        assertEquals(completionRequest.completedDate(), response.completedDate());
        assertEquals(completionRequest.notes(), response.notes());
        assertEquals(Instant.parse("2026-12-20T12:00:00Z"), response.createdAt());
    }

    @Test
    void completeTask_shouldThrowException_whenTaskDoesNotExist() {
        when(maintenanceTaskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(
                TaskNotFoundException.class,
                () -> maintenanceTaskService.completeTask(999L, completionRequest)
        );

        verify(maintenanceTaskRepository).findById(999L);
        verifyNoInteractions(completedTaskRepository);
        verify(maintenanceTaskRepository, never())
                .save(any(MaintenanceTask.class));
    }

    @Test
    void completeTask_shouldThrowException_whenCompletionDateIsInFuture() {
        CompletedTaskRequest futureRequest = new CompletedTaskRequest(
                LocalDate.now(clock).plusDays(1),
                "Future maintenance");

        when(maintenanceTaskRepository.findById(1L)).thenReturn(Optional.of(task));

        LocalDate originalDueDate = task.getNextDueDate();

        assertThrows(
                InvalidCompletionDateException.class,
                () -> maintenanceTaskService.completeTask(1L, futureRequest)
        );

        verify(completedTaskRepository, never()).save(any(CompletedTask.class));

        assertEquals(originalDueDate, task.getNextDueDate());
    }

    @Test
    void completeTask_shouldThrowException_whenCompletionDateConflictsWithHistory() {
        when(completedTaskRepository
                .existsByTask_IdAndCompletedDateGreaterThanEqual(1L, completionRequest.completedDate()))
                .thenReturn(true);

        when(maintenanceTaskRepository.findById(1L)).thenReturn(Optional.of(task));

        LocalDate originalDueDate = task.getNextDueDate();

        assertThrows(
                InvalidCompletionDateException.class,
                () -> maintenanceTaskService.completeTask(1L, completionRequest)
        );

        verify(completedTaskRepository, never()).save(any(CompletedTask.class));

        assertEquals(originalDueDate, task.getNextDueDate());
    }

    @Test
    void completeTask_shouldPropagateException_whenCompletionSaveFails() {
        when(maintenanceTaskRepository.findById(1L)).thenReturn(Optional.of(task));

        when(completedTaskRepository
                .existsByTask_IdAndCompletedDateGreaterThanEqual(1L, completionRequest.completedDate()))
                .thenReturn(false);

        when(completedTaskRepository
                .save(any(CompletedTask.class)))
                .thenThrow(new IllegalStateException("Unable to save completion"));

        LocalDate originalDueDate = task.getNextDueDate();

        assertThrows(
                IllegalStateException.class,
                () -> maintenanceTaskService.completeTask(1L, completionRequest)
        );

        assertEquals(originalDueDate, task.getNextDueDate());

        verify(completedTaskRepository)
                .save(any(CompletedTask.class));

        verify(maintenanceTaskRepository, never())
                .save(any(MaintenanceTask.class));
    }

    @Test
    void getCompletionHistory_shouldReturnCompletions_whenHistoryExists() {
        CompletedTask completion1 = new CompletedTask(
                task,
                LocalDate.of(2026, 12, 20),
                "Replaced filter"
        );

        CompletedTask completion2 = new CompletedTask(
                task,
                LocalDate.of(2026, 9, 20),
                "Replaced previous filter"
        );

        ReflectionTestUtils.setField(completion1, "id", 10L);
        ReflectionTestUtils.setField(completion2, "id", 11L);
        ReflectionTestUtils.setField(completion1, "createdAt", Instant.parse("2026-12-20T12:00:00Z"));
        ReflectionTestUtils.setField(completion2, "createdAt", Instant.parse("2026-09-20T12:00:00Z"));

        when(maintenanceTaskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        when(completedTaskRepository
                .findAllByTask_IdOrderByCompletedDateDescIdDesc(1L))
                .thenReturn(List.of(completion1, completion2));

        List<CompletedTaskResponse> response =
                maintenanceTaskService.getCompletionHistory(1L);

        assertEquals(2, response.size());

        assertEquals(10L, response.getFirst().id());
        assertEquals(1L, response.getFirst().taskId());
        assertEquals(completion1.getCompletedDate(), response.get(0).completedDate());
        assertEquals(completion1.getNotes(), response.get(0).notes());

        assertEquals(11L, response.get(1).id());
        assertEquals(1L, response.get(1).taskId());
        assertEquals(completion2.getCompletedDate(), response.get(1).completedDate());
        assertEquals(completion2.getNotes(), response.get(1).notes());
    }

    @Test
    void getCompletionHistory_shouldReturnEmptyList_whenNoHistoryExists() {
        when(maintenanceTaskRepository.findById(1L)).thenReturn(Optional.of(task));

        when(completedTaskRepository
                .findAllByTask_IdOrderByCompletedDateDescIdDesc(1L))
                .thenReturn(List.of());

        List<CompletedTaskResponse> response = maintenanceTaskService.getCompletionHistory(1L);

        assertTrue(response.isEmpty());

        verify(completedTaskRepository).findAllByTask_IdOrderByCompletedDateDescIdDesc(1L);
    }

    @Test
    void getCompletionHistory_shouldThrowException_whenTaskDoesNotExist() {
        when(maintenanceTaskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(
                TaskNotFoundException.class,
                () -> maintenanceTaskService.getCompletionHistory(999L)
        );

        verify(completedTaskRepository, never()).findAllByTask_IdOrderByCompletedDateDescIdDesc(999L);
    }

    @Test
    void getAllTasks_shouldReturnAllTasks_whenNoFiltersProvided() {
        when(maintenanceTaskRepository.findAll()).thenReturn(createFilteringTasks());

        List<MaintenanceTaskResponse> response = maintenanceTaskService.getAllTasks(null, null);

        assertEquals(4, response.size());
        assertEquals(
                List.of(1L, 2L, 3L, 4L),
                response.stream()
                        .map(MaintenanceTaskResponse::id)
                        .sorted()
                        .toList()
        );
    }

    @Test
    void getAllTasks_shouldFilterByCategory() {
        when(maintenanceTaskRepository.findAll()).thenReturn(createFilteringTasks());

        List<MaintenanceTaskResponse> response = maintenanceTaskService.getAllTasks(Category.HVAC, null);

        assertEquals(2, response.size());
        assertEquals(
                List.of(1L, 2L),
                response.stream()
                        .map(MaintenanceTaskResponse::id)
                        .sorted()
                        .toList()
        );
        assertTrue(response.stream().allMatch(task -> task.category() == Category.HVAC));
    }

    @Test
    void getAllTasks_shouldFilterByStatus() {
        when(maintenanceTaskRepository.findAll()).thenReturn(createFilteringTasks());

        List<MaintenanceTaskResponse> response = maintenanceTaskService.getAllTasks(null, TaskStatus.OVERDUE);

        assertEquals(2, response.size());
        assertEquals(
                List.of(1L, 3L),
                response.stream()
                        .map(MaintenanceTaskResponse::id)
                        .sorted()
                        .toList()
        );
        assertTrue(response.stream().allMatch(task -> task.status() == TaskStatus.OVERDUE));
    }

    @Test
    void getAllTasks_shouldFilterByCategoryAndStatus() {
        when(maintenanceTaskRepository.findAll()).thenReturn(createFilteringTasks());

        List<MaintenanceTaskResponse> response = maintenanceTaskService.getAllTasks(Category.HVAC, TaskStatus.OVERDUE);

        MaintenanceTaskResponse matchingTask = response.getFirst();

        assertEquals(1, response.size());
        assertEquals(1L, matchingTask.id());
        assertEquals(Category.HVAC, matchingTask.category());
        assertEquals(TaskStatus.OVERDUE, matchingTask.status());
    }

    @Test
    void getAllTasks_shouldReturnEmptyList_whenNoTasksMatch() {
        when(maintenanceTaskRepository.findAll()).thenReturn(createFilteringTasks());

        List<MaintenanceTaskResponse> response = maintenanceTaskService.getAllTasks(Category.AUTOMOTIVE, TaskStatus.UPCOMING);

        assertTrue(response.isEmpty());
    }

    private MaintenanceTask createTestTask(
            Long id,
            String name,
            Category category,
            LocalDate dueDate
    ) {
       MaintenanceTask testTask = new MaintenanceTask(
               name,
               "Test description",
               category,
               3,
               IntervalUnit.MONTHS,
               dueDate
       );
       ReflectionTestUtils.setField(testTask, "id", id);
       ReflectionTestUtils.setField(testTask, "createdAt", Instant.parse("2026-12-19T12:00:00Z"));

       return testTask;
    }

    private List<MaintenanceTask> createFilteringTasks() {
        return List.of(
                createTestTask(
                        1L,
                        "Replace HVAC filter",
                        Category.HVAC,
                        LocalDate.of(2026, 12, 20)
                ),
                createTestTask(
                        2L,
                        "Inspect furnace",
                        Category.HVAC,
                        LocalDate.of(2027, 1, 2)
                ),
                createTestTask(
                        3L,
                        "Change vehicle oil",
                        Category.AUTOMOTIVE,
                        LocalDate.of(2026, 12, 25)
                ),
                createTestTask(
                        4L,
                        "Replace brake pads",
                        Category.AUTOMOTIVE,
                        LocalDate.of(2027, 1, 15)
                )
        );
    }
}
