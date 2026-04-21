package com.example.appraisal_system.repository;

import com.example.appraisal_system.entity.Goal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GoalRepository extends JpaRepository<Goal, Long> {

    // Custom Queries
    List<Goal> findByEmployeeId(Long employeeId);

    List<Goal> findByCycleId(Long cycleId);
}