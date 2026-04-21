package com.example.appraisal_system.dto;

public class HrAssignUserResponse {
    private Long id;
    private String email;
    private String role;
    private String permissions;
    private String message;

    public HrAssignUserResponse(Long id, String email, String role, String permissions, String message) {
        this.id = id;
        this.email = email;
        this.role = role;
        this.permissions = permissions;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getPermissions() {
        return permissions;
    }

    public String getMessage() {
        return message;
    }
}
