package com.example.appraisal_system.repository;

import com.example.appraisal_system.entity.Task;
import com.example.appraisal_system.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByEmployeeIdOrderByDueDateAsc(Long employeeId);
    List<Task> findByManagerIdOrderByDueDateAsc(Long managerId);
    List<Task> findByEmployeeIdAndStatus(Long employeeId, TaskStatus status);
    List<Task> findByManagerIdAndStatus(Long managerId, TaskStatus status);
    List<Task> findByNotificationTimeBeforeAndNotificationSentFalse(LocalDateTime now);
}
