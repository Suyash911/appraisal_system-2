package com.example.appraisal_system.service;

import com.example.appraisal_system.dto.HrAssignUserRequest;
import com.example.appraisal_system.dto.HrAssignUserResponse;
import com.example.appraisal_system.dto.HrBootstrapRequest;
import com.example.appraisal_system.entity.Employee;
import com.example.appraisal_system.entity.Manager;
import com.example.appraisal_system.entity.Role;
import com.example.appraisal_system.repository.EmployeeRepository;
import com.example.appraisal_system.repository.ManagerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class HrService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ManagerRepository managerRepository;

    @Autowired
    private EmailService emailService;

    public HrAssignUserResponse assignUser(HrAssignUserRequest request) {
        validateRequest(request);

        String email = normalizeEmail(request.getEmail());
        ensureEmailNotTaken(email);
        String permissions = normalizePermissions(request.getPermissions());

        if (request.getRole() == Role.MANAGER) {
            Manager manager = new Manager();
            manager.setName(request.getName().trim());
            manager.setEmail(email);
            manager.setPassword(request.getPassword());
            manager.setPermissions(permissions);
            Manager saved = managerRepository.save(manager);

            if (Boolean.TRUE.equals(request.getSendWelcomeEmail()) || Boolean.TRUE.equals(request.getNotifyByEmail())) {
                emailService.sendWelcomeCredentialsEmail(
                        saved.getName(),
                        saved.getEmail(),
                        "MANAGER",
                        request.getPassword(),
                        Boolean.TRUE.equals(request.getMustChangePassword())
                );
            }

            return new HrAssignUserResponse(
                    saved.getId(),
                    saved.getEmail(),
                    "MANAGER",
                    saved.getPermissions(),
                    "Manager assigned by HR"
            );
        }

        Employee employee = new Employee();
        employee.setName(request.getName().trim());
        employee.setEmail(email);
        employee.setPassword(request.getPassword());
        employee.setRole(request.getRole());
        employee.setPermissions(permissions);
        employee.setDepartment(blankToNull(request.getDepartment()));
        employee.setDesignation(blankToNull(request.getDesignation()));

        if (request.getManagerId() != null) {
            Manager manager = managerRepository.findById(request.getManagerId())
                    .orElseThrow(() -> new RuntimeException("Manager not found for managerId"));
            employee.setManager(manager);
        }

        Employee saved = employeeRepository.save(employee);

        if (Boolean.TRUE.equals(request.getSendWelcomeEmail()) || Boolean.TRUE.equals(request.getNotifyByEmail())) {
            emailService.sendWelcomeCredentialsEmail(
                saved.getName(),
                saved.getEmail(),
                saved.getRole() != null ? saved.getRole().name() : "EMPLOYEE",
                request.getPassword(),
                Boolean.TRUE.equals(request.getMustChangePassword())
            );
        }

        return new HrAssignUserResponse(
                saved.getId(),
                saved.getEmail(),
                saved.getRole().name(),
                saved.getPermissions(),
                "User assigned by HR"
        );
    }

    public HrAssignUserResponse bootstrapHr(HrBootstrapRequest request) {
        if (request == null) {
            throw new RuntimeException("Request is required");
        }
        if (isBlank(request.getName()) || isBlank(request.getEmail()) || isBlank(request.getPassword())) {
            throw new RuntimeException("Name, email and password are required");
        }

        boolean hrExists = employeeRepository.findAll().stream()
                .anyMatch(employee -> employee.getRole() == Role.HR);
        if (hrExists) {
            throw new RuntimeException("HR user already exists. Use /hr/assign-user.");
        }

        String email = normalizeEmail(request.getEmail());
        ensureEmailNotTaken(email);

        Employee hr = new Employee();
        hr.setName(request.getName().trim());
        hr.setEmail(email);
        hr.setPassword(request.getPassword());
        hr.setRole(Role.HR);
        hr.setPermissions("HR_ASSIGN_USER,USER_READ,USER_WRITE");
        hr.setDepartment("Human Resources");
        hr.setDesignation("HR Admin");

        Employee saved = employeeRepository.save(hr);
        return new HrAssignUserResponse(
                saved.getId(),
                saved.getEmail(),
                saved.getRole().name(),
                saved.getPermissions(),
                "HR bootstrap user created"
        );
    }

    private void validateRequest(HrAssignUserRequest request) {
        if (request == null) {
            throw new RuntimeException("Request is required");
        }
        if (isBlank(request.getName())) {
            throw new RuntimeException("Name is required");
        }
        if (isBlank(request.getEmail())) {
            throw new RuntimeException("Email is required");
        }
        if (isBlank(request.getPassword())) {
            throw new RuntimeException("Password is required");
        }
        if (request.getRole() == null) {
            throw new RuntimeException("Role is required");
        }
    }

    private void ensureEmailNotTaken(String email) {
        if (!employeeRepository.findAllByEmailIgnoreCase(email).isEmpty()) {
            throw new RuntimeException("Email is already assigned to an employee");
        }
        if (!managerRepository.findAllByEmailIgnoreCase(email).isEmpty()) {
            throw new RuntimeException("Email is already assigned to a manager");
        }
    }

    private String normalizePermissions(List<String> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            return "";
        }
        List<String> cleaned = permissions.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .distinct()
                .collect(Collectors.toCollection(ArrayList::new));

        return String.join(",", cleaned);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private String blankToNull(String value) {
        if (isBlank(value)) {
            return null;
        }
        return value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
