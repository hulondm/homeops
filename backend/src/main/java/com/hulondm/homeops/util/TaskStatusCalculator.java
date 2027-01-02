package com.hulondm.homeops.util;

import com.hulondm.homeops.enums.TaskStatus;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class TaskStatusCalculator {

    public static TaskStatus calculateStatus(LocalDate nextDueDate, LocalDate today) {
        long daysBetween = ChronoUnit.DAYS.between(today, nextDueDate);

        if (daysBetween < 0) {
            return TaskStatus.OVERDUE;
        } else if (daysBetween == 0) {
            return TaskStatus.DUE_TODAY;
        } else if (daysBetween >= 1 && daysBetween <= 7) {
            return TaskStatus.UPCOMING;
        } else {
            return TaskStatus.SCHEDULED;
        }
    }
}
