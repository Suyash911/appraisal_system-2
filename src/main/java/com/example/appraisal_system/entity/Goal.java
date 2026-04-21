package com.example.appraisal_system.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "goals")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Goal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private LocalDate targetDate;
    private String managerRemarks;
    private String employeeRemarks;

    private String status; // NOT_STARTED / IN_PROGRESS / COMPLETED
    private int progress;  // 0-100

    private LocalDateTime createdAt;

    // 🔗 Relationship with Employee
    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;

    // 🔗 Relationship with AppraisalCycle
    @ManyToOne
    @JoinColumn(name = "cycle_id")
    private AppraisalCycle cycle;

    // Constructors
    public Goal() {}

    // Getters & Setters
    public Long getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getTargetDate() { return targetDate; }
    public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }

    public String getManagerRemarks() { return managerRemarks; }
    public void setManagerRemarks(String managerRemarks) { this.managerRemarks = managerRemarks; }

    public String getEmployeeRemarks() { return employeeRemarks; }
    public void setEmployeeRemarks(String employeeRemarks) { this.employeeRemarks = employeeRemarks; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getProgress() { return progress; }
    public void setProgress(int progress) { this.progress = progress; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }

    public AppraisalCycle getCycle() { return cycle; }
    public void setCycle(AppraisalCycle cycle) { this.cycle = cycle; }
}
