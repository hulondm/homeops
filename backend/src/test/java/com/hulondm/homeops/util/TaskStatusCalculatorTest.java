package com.hulondm.homeops.util;

import com.hulondm.homeops.enums.TaskStatus;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TaskStatusCalculatorTest {

    @ParameterizedTest
    @CsvSource({
            "-14, OVERDUE",
            "-1, OVERDUE",
            "0, DUE_TODAY",
            "1, UPCOMING",
            "7, UPCOMING",
            "8, SCHEDULED",
            "31, SCHEDULED"
    })
    void calculateStatus_shouldReturnCorrectStatus(int daysUntilDue, TaskStatus expectedStatus) {
        LocalDate today = LocalDate.of(2027, 1, 15);
        LocalDate dueDate = today.plusDays(daysUntilDue);

        assertEquals(expectedStatus, TaskStatusCalculator.calculateStatus(dueDate, today));
    }
}
