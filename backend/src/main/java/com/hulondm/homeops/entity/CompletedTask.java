package com.hulondm.homeops.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.PastOrPresent;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "completed_task")
public class CompletedTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "task_id", nullable = false)
    private MaintenanceTask task;

    @Column(name = "completed_date", nullable = false)
    @PastOrPresent
    private LocalDate completedDate;

    @Column(name = "notes", length = 2000)
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected CompletedTask() {

    }

    public CompletedTask(MaintenanceTask task, LocalDate completedDate, String notes) {
        this.task = task;
        this.completedDate = completedDate;
        this.notes = notes;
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

    public MaintenanceTask getTask() {
        return task;
    }

    public LocalDate getCompletedDate() {
        return completedDate;
    }

    public String getNotes() {
        return notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
