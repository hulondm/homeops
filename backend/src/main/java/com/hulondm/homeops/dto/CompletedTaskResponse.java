package com.hulondm.homeops.dto;

import java.time.Instant;
import java.time.LocalDate;

public record CompletedTaskResponse(
        Long id,
        Long taskId,
        LocalDate completedDate,
        String notes,
        Instant createdAt
) {
}
