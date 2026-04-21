package com.example.appraisal_system.service;

import com.example.appraisal_system.entity.Task;
import com.example.appraisal_system.entity.TaskStatus;
import com.example.appraisal_system.entity.Employee;
import com.example.appraisal_system.entity.Manager;
import com.example.appraisal_system.repository.TaskRepository;
import com.example.appraisal_system.repository.EmployeeRepository;
import com.example.appraisal_system.repository.ManagerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ManagerRepository managerRepository;

    @Autowired
    private EmailService emailService;

    public Task createTask(Long managerId, Long employeeId, Task taskPayload) {
        Manager manager = managerRepository.findById(managerId)
                .orElseThrow(() -> new RuntimeException("Manager not found"));
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Task task = new Task();
        task.setTitle(taskPayload.getTitle());
        task.setDescription(taskPayload.getDescription());
        task.setManager(manager);
        task.setEmployee(employee);
        task.setDueDate(taskPayload.getDueDate());
        task.setNotificationTime(taskPayload.getNotificationTime());
        task.setManagerNotes(taskPayload.getManagerNotes());
        task.setStatus(TaskStatus.ASSIGNED);
        task.setAssignedAt(LocalDateTime.now());

        Task saved = taskRepository.save(task);
        emailService.sendTaskAssignmentEmail(saved);
        return saved;
    }

    public List<Task> getTasksByEmployee(Long employeeId) {
        return taskRepository.findByEmployeeIdOrderByDueDateAsc(employeeId);
    }

    public List<Task> getTasksByManager(Long managerId) {
        return taskRepository.findByManagerIdOrderByDueDateAsc(managerId);
    }

    public Task getTaskById(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
    }

    public Task updateTaskStatus(Long taskId, TaskStatus status, String employeeNotes) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        task.setStatus(status);
        if (employeeNotes != null) {
            task.setEmployeeNotes(employeeNotes);
        }

        if (status == TaskStatus.COMPLETED) {
            task.setCompletedAt(LocalDateTime.now());
            emailService.sendTaskCompletionEmail(task);
        }

        return taskRepository.save(task);
    }

    public Task updateTaskNotes(Long taskId, String managerNotes) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (managerNotes != null) {
            task.setManagerNotes(managerNotes);
        }

        return taskRepository.save(task);
    }

    public void sendPendingTaskNotifications() {
        LocalDateTime now = LocalDateTime.now();
        List<Task> pendingTasks = taskRepository.findByNotificationTimeBeforeAndNotificationSentFalse(now);

        for (Task task : pendingTasks) {
            emailService.sendTaskNotificationEmail(task);
            task.setNotificationSent(true);
            taskRepository.save(task);
        }
    }

    public void delete(Long taskId) {
        taskRepository.deleteById(taskId);
    }
}
