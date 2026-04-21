package com.example.appraisal_system.dto;

public class LoginResponse {
    private String email;
    private String role;
    private String permissions;
    private String message;
    private String token;

    public LoginResponse(String email, String role, String permissions, String message, String token) {
        this.email = email;
        this.role = role;
        this.permissions = permissions;
        this.message = message;
        this.token = token;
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

    public String getToken() {
        return token;
    }
}
