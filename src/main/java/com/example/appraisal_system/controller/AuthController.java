package com.example.appraisal_system.controller;

import com.example.appraisal_system.dto.*;
import com.example.appraisal_system.entity.Employee;
import com.example.appraisal_system.entity.Manager;
import com.example.appraisal_system.repository.EmployeeRepository;
import com.example.appraisal_system.repository.ManagerRepository;
import com.example.appraisal_system.service.EmailService;
import com.example.appraisal_system.service.JwtService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping({"/auth", "/api/auth"})
@CrossOrigin
public class AuthController {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ManagerRepository managerRepository;

    @Autowired
    private JwtService jwtService;

        @Autowired
        private EmailService emailService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (request.getEmail() == null || request.getPassword() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Email and password are required");
        }

        String email = request.getEmail().trim();

        List<Manager> managerMatches = managerRepository.findAllByEmailIgnoreCase(email);
        Optional<Manager> managerOpt = managerMatches.stream()
                .sorted(Comparator.comparing(Manager::getId).reversed())
                .filter(manager -> manager.getPassword() != null)
                .filter(manager -> manager.getPassword().equals(request.getPassword()))
                .findFirst();

        if (managerOpt.isPresent()) {
            Manager manager = managerOpt.get();
            String token = jwtService.generateToken(manager.getEmail(), "MANAGER", manager.getPermissions());
            return ResponseEntity.ok(
                    new LoginResponse(
                            manager.getEmail(),
                            "MANAGER",
                            manager.getPermissions(),
                            "Login successful",
                            token
                    )
            );
        }

        List<Employee> matches = employeeRepository.findAllByEmailIgnoreCase(email);

        if (matches.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User not found");
        }

        Optional<Employee> userOpt = matches.stream()
                .sorted(Comparator.comparing(Employee::getId).reversed())
                .filter(employee -> employee.getPassword() != null)
                .filter(employee -> employee.getPassword().equals(request.getPassword()))
                .findFirst();

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid password");
        }

        Employee user = userOpt.get();

        if (user.getRole() == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("User role is not configured");
        }

        String token = jwtService.generateToken(user.getEmail(), user.getRole().name(), user.getPermissions());
        return ResponseEntity.ok(
                new LoginResponse(
                        user.getEmail(),
                        user.getRole().name(),
                        user.getPermissions(),
                        "Login successful",
                        token
                )
        );
    }

        @PutMapping("/change-password")
        public ResponseEntity<?> changePassword(
                        @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                        @RequestBody ChangePasswordRequest request
        ) {
                if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing or invalid Authorization header");
                }

                String token = authorizationHeader.substring(7).trim();
                if (token.isEmpty() || !jwtService.isTokenFormatValid(token)) {
                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid JWT token");
                }

                if (request == null || request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email is required");
                }

                String providedOldPassword = request.getOldPassword();
                if (providedOldPassword == null || providedOldPassword.trim().isEmpty()) {
                        providedOldPassword = request.getCurrentPassword();
                }
                if (providedOldPassword == null || providedOldPassword.trim().isEmpty()) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Current password is required");
                }
                if (request.getNewPassword() == null || request.getNewPassword().trim().isEmpty()) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("New password is required");
                }

                String email = request.getEmail().trim().toLowerCase();
                String newPassword = request.getNewPassword();
                final String currentPassword = providedOldPassword;

                if (!jwtService.isTokenValid(token, email)) {
                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("JWT token does not match requested user");
                }

                List<Manager> managers = managerRepository.findAllByEmailIgnoreCase(email);
                Optional<Manager> managerMatch = managers.stream()
                                .sorted(Comparator.comparing(Manager::getId).reversed())
                                .filter(manager -> manager.getPassword() != null)
                                .filter(manager -> manager.getPassword().equals(currentPassword))
                                .findFirst();

                if (managerMatch.isPresent()) {
                        Manager manager = managerMatch.get();
                        manager.setPassword(newPassword);
                        managerRepository.save(manager);

                        if (Boolean.TRUE.equals(request.getNotifyByEmail()) || Boolean.TRUE.equals(request.getSendEmailNotification())) {
                                emailService.sendPasswordChangedEmail(manager.getName(), manager.getEmail(), "MANAGER");
                        }

                        return ResponseEntity.ok("Password updated successfully");
                }

                List<Employee> employees = employeeRepository.findAllByEmailIgnoreCase(email);
                Optional<Employee> employeeMatch = employees.stream()
                                .sorted(Comparator.comparing(Employee::getId).reversed())
                                .filter(employee -> employee.getPassword() != null)
                                .filter(employee -> employee.getPassword().equals(currentPassword))
                                .findFirst();

                if (employeeMatch.isPresent()) {
                        Employee employee = employeeMatch.get();
                        employee.setPassword(newPassword);
                        employeeRepository.save(employee);

                        if (Boolean.TRUE.equals(request.getNotifyByEmail()) || Boolean.TRUE.equals(request.getSendEmailNotification())) {
                                String role = employee.getRole() != null ? employee.getRole().name() : "EMPLOYEE";
                                emailService.sendPasswordChangedEmail(employee.getName(), employee.getEmail(), role);
                        }

                        return ResponseEntity.ok("Password updated successfully");
                }

                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Current password is invalid");
        }
}
