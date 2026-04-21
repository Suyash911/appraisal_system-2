package com.example.appraisal_system.controller;

import com.example.appraisal_system.entity.Goal;
import com.example.appraisal_system.service.GoalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/goals")
public class GoalController {

    @Autowired
    private GoalService goalService;

    // CREATE GOAL
    @PostMapping("/employee/{empId}/cycle/{cycleId}")
    public Goal createGoal(@PathVariable Long empId,
                           @PathVariable Long cycleId,
                           @RequestBody Goal goal) {
        return goalService.createGoal(empId, cycleId, goal);
    }

    // GET GOALS BY EMPLOYEE
    @GetMapping("/employee/{empId}")
    public List<Goal> getGoalsByEmployee(@PathVariable Long empId) {
        return goalService.getGoalsByEmployee(empId);
    }

    // GET GOALS BY CYCLE
    @GetMapping("/cycle/{cycleId}")
    public List<Goal> getGoalsByCycle(@PathVariable Long cycleId) {
        return goalService.getGoalsByCycle(cycleId);
    }

    // UPDATE PROGRESS
    @PutMapping("/{goalId}")
    public Goal updateGoal(@PathVariable Long goalId,
                           @RequestBody Goal goal) {
        return goalService.updateGoal(goalId, goal);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public String deleteGoal(@PathVariable Long id) {
        goalService.deleteGoal(id);
        return "Goal deleted successfully!";
    }
}
