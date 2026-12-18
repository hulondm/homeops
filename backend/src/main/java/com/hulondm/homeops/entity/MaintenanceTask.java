package com.hulondm.homeops.entity;

import com.hulondm.homeops.enums.Category;
import com.hulondm.homeops.enums.IntervalUnit;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "maintenance_task")
public class MaintenanceTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    @NotBlank
    private String name;

    @Column(name = "description", length = 2000)
    private String description;

    @Column(name = "category", nullable = false)
    @Enumerated(EnumType.STRING)
    private Category category;

    @Column(name = "interval_value", nullable = false)
    @Positive
    private Integer intervalValue;

    @Column(name = "interval_unit", nullable = false)
    @Enumerated(EnumType.STRING)
    private IntervalUnit intervalUnit;

    @Column(name = "next_due_date", nullable = false)
    private LocalDate nextDueDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected MaintenanceTask() {

    }

    public MaintenanceTask(String name, String description, Category category, Integer intervalValue, IntervalUnit intervalUnit, LocalDate nextDueDate) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.intervalValue = intervalValue;
        this.intervalUnit = intervalUnit;
        this.nextDueDate = nextDueDate;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public Integer getIntervalValue() {
        return intervalValue;
    }

    public IntervalUnit getIntervalUnit() {
        return intervalUnit;
    }

    public LocalDate getNextDueDate() {
        return nextDueDate;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public void setIntervalValue(Integer intervalValue) {
        this.intervalValue = intervalValue;
    }

    public void setIntervalUnit(IntervalUnit intervalUnit) {
        this.intervalUnit = intervalUnit;
    }

    public void setNextDueDate(LocalDate nextDueDate) {
        this.nextDueDate = nextDueDate;
    }
}
