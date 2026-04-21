package com.example.appraisal_system.controller;

import com.example.appraisal_system.entity.Task;
import com.example.appraisal_system.entity.TaskStatus;
import com.example.appraisal_system.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
@CrossOrigin
public class TaskController {

    @Autowired
    private TaskService taskService;

    @PostMapping("/manager/{managerId}/employee/{employeeId}")
    public Task assignTask(@PathVariable Long managerId, @PathVariable Long employeeId, @RequestBody Task task) {
        return taskService.createTask(managerId, employeeId, task);
    }

    @GetMapping("/employee/{employeeId}")
    public List<Task> getTasksByEmployee(@PathVariable Long employeeId) {
        return taskService.getTasksByEmployee(employeeId);
    }

    @GetMapping("/manager/{managerId}")
    public List<Task> getTasksByManager(@PathVariable Long managerId) {
        return taskService.getTasksByManager(managerId);
    }

    @GetMapping("/{taskId}")
    public Task getTask(@PathVariable Long taskId) {
        return taskService.getTaskById(taskId);
    }

    @PutMapping("/{taskId}/status")
    public Task updateTaskStatus(@PathVariable Long taskId, @RequestParam String status, @RequestParam(required = false) String notes) {
        TaskStatus taskStatus = TaskStatus.valueOf(status.toUpperCase());
        return taskService.updateTaskStatus(taskId, taskStatus, notes);
    }

    @PutMapping("/{taskId}/notes")
    public Task updateTaskNotes(@PathVariable Long taskId, @RequestParam String managerNotes) {
        return taskService.updateTaskNotes(taskId, managerNotes);
    }

    @DeleteMapping("/{taskId}")
    public String deleteTask(@PathVariable Long taskId) {
        taskService.delete(taskId);
        return "Task deleted successfully!";
    }
}
