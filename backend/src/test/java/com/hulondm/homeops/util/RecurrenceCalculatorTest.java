package com.hulondm.homeops.util;

import com.hulondm.homeops.enums.IntervalUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RecurrenceCalculatorTest {

    @ParameterizedTest
    @CsvSource({
            "2027-01-15, 10, DAYS, 2027-01-25",
            "2027-01-15, 2, WEEKS, 2027-01-29",
            "2027-01-15, 3, MONTHS, 2027-04-15",
            "2027-01-15, 1, YEARS, 2028-01-15",
            "2027-01-31, 1, MONTHS, 2027-02-28",
            "2028-01-31, 1, MONTHS, 2028-02-29",
            "2028-02-29, 1, YEARS, 2029-02-28",
            "2026-12-31, 1, DAYS, 2027-01-01"
    })
    void calculateNextDueDate_shouldReturnCorrectDate_withValidInput(
            LocalDate completedDate,
            int intervalValue,
            IntervalUnit intervalUnit,
            LocalDate expected
    ) {
        LocalDate result = RecurrenceCalculator.calculateNextDueDate(completedDate, intervalValue, intervalUnit);
        assertEquals(expected, result);
    }

    @Test
    void calculateNextDueDate_shouldThrowException_withZeroInterval() {
        LocalDate completedDate = LocalDate.of(2027, 1, 15);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> RecurrenceCalculator.calculateNextDueDate(completedDate, 0, IntervalUnit.DAYS)
        );

        assertEquals("Interval unit must be a positive integer", exception.getMessage());
    }

    @Test
    void calculateNextDueDate_shouldThrowException_withNegativeInterval() {
        LocalDate completedDate = LocalDate.of(2027, 1, 15);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> RecurrenceCalculator.calculateNextDueDate(completedDate, -1, IntervalUnit.DAYS)
        );

        assertEquals("Interval unit must be a positive integer", exception.getMessage());
    }
}
