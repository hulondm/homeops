package com.hulondm.homeops.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CompletedTaskRequest(
        @NotNull @PastOrPresent LocalDate completedDate,
        @Size(max = 2000) String notes
) {
}
