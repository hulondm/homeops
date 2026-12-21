package com.hulondm.homeops.repository;

import com.hulondm.homeops.entity.CompletedTask;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompletedTaskRepository extends JpaRepository<CompletedTask, Long> {

    void deleteByTask_Id(Long taskId);
}
