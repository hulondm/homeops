package com.hulondm.homeops.util;

import com.hulondm.homeops.enums.IntervalUnit;

import java.time.LocalDate;

public class RecurrenceCalculator {

    public static LocalDate calculateNextDueDate(
            LocalDate completedDate,
            int intervalValue,
            IntervalUnit intervalUnit
    ) {
        if (intervalValue <= 0) {
            throw new IllegalArgumentException("Interval unit must be a positive integer");
        }

        LocalDate nextDate = switch (intervalUnit) {
            case IntervalUnit.DAYS -> completedDate.plusDays(intervalValue);
            case IntervalUnit.WEEKS -> completedDate.plusWeeks(intervalValue);
            case IntervalUnit.MONTHS -> completedDate.plusMonths(intervalValue);
            case IntervalUnit.YEARS -> completedDate.plusYears(intervalValue);
        };

        return nextDate;
    }
}
