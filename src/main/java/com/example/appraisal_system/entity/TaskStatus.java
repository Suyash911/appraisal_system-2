package com.example.appraisal_system.entity;

public enum TaskStatus {
    ASSIGNED,      // Task just assigned to employee
    IN_PROGRESS,   // Employee started working on it
    COMPLETED,     // Employee marked as complete
    OVERDUE        // Task exceeded due date
}
