package com.hulondm.homeops.repository;

import com.hulondm.homeops.entity.CompletedTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface CompletedTaskRepository extends JpaRepository<CompletedTask, Long> {

    void deleteByTask_Id(Long taskId);

    List<CompletedTask> findAllByTask_IdOrderByCompletedDateDescIdDesc(Long taskId);

    boolean existsByTask_IdAndCompletedDateGreaterThanEqual(Long taskId, LocalDate completedDate);
}
