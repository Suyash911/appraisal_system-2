package com.example.appraisal_system.service;

import com.example.appraisal_system.entity.*;
import com.example.appraisal_system.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class GoalService {

    @Autowired
    private GoalRepository goalRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AppraisalCycleRepository cycleRepository;

    // CREATE GOAL
    public Goal createGoal(Long employeeId, Long cycleId, Goal goal) {

        Employee employee = employeeRepository.findById(employeeId).orElseThrow();
        AppraisalCycle cycle = cycleRepository.findById(cycleId).orElseThrow();

        goal.setEmployee(employee);
        goal.setCycle(cycle);
        goal.setCreatedAt(LocalDateTime.now());
        if (goal.getStatus() == null || goal.getStatus().isBlank()) {
            goal.setStatus("NOT_STARTED");
        }

        return goalRepository.save(goal);
    }

    // GET GOALS BY EMPLOYEE
    public List<Goal> getGoalsByEmployee(Long employeeId) {
        return goalRepository.findByEmployeeId(employeeId);
    }

    // GET GOALS BY CYCLE
    public List<Goal> getGoalsByCycle(Long cycleId) {
        return goalRepository.findByCycleId(cycleId);
    }

    // UPDATE PROGRESS
    public Goal updateGoal(Long goalId, Goal updatedGoal) {
        Goal goal = goalRepository.findById(goalId).orElseThrow();

        goal.setTitle(updatedGoal.getTitle());
        goal.setDescription(updatedGoal.getDescription());
        goal.setTargetDate(updatedGoal.getTargetDate());
        goal.setManagerRemarks(updatedGoal.getManagerRemarks());
        goal.setEmployeeRemarks(updatedGoal.getEmployeeRemarks());
        goal.setProgress(updatedGoal.getProgress());
        goal.setStatus(updatedGoal.getStatus());

        return goalRepository.save(goal);
    }

    // DELETE
    public void deleteGoal(Long id) {
        goalRepository.deleteById(id);
    }
}
