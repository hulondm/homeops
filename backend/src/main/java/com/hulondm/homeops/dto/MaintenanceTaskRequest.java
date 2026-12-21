package com.hulondm.homeops.dto;

import com.hulondm.homeops.enums.Category;
import com.hulondm.homeops.enums.IntervalUnit;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record MaintenanceTaskRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 2000) String description,
        @NotNull Category category,
        @NotNull @Positive Integer intervalValue,
        @NotNull IntervalUnit intervalUnit,
        @NotNull LocalDate nextDueDate
        ) { }
