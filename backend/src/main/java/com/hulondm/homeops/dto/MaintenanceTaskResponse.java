package com.hulondm.homeops.dto;

import com.hulondm.homeops.enums.Category;
import com.hulondm.homeops.enums.IntervalUnit;
import com.hulondm.homeops.enums.TaskStatus;

import java.time.Instant;
import java.time.LocalDate;

public record MaintenanceTaskResponse(
        Long id,
        String name,
        String description,
        Category category,
        Integer intervalValue,
        IntervalUnit intervalUnit,
        LocalDate nextDueDate,
        Instant createdAt,
        TaskStatus status
) { }
