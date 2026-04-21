package com.example.appraisal_system.controller;

import com.example.appraisal_system.entity.Appraisal;
import com.example.appraisal_system.entity.Employee;
import com.example.appraisal_system.entity.Manager;
import com.example.appraisal_system.repository.ManagerRepository;
import com.example.appraisal_system.service.ManagerService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/manager")
@CrossOrigin
public class ManagerController {

    @Autowired
    private ManagerService managerService;

    // ✅ NEW: Repository for simple GET/POST
    @Autowired
    private ManagerRepository managerRepository;


    // 🔹 Get all managers
    @GetMapping
    public List<Manager> getAllManagers() {
        return managerRepository.findAll();
    }

    // 🔹 Get manager by ID
    @GetMapping("/{id}")
    public Manager getManagerById(@PathVariable Long id) {
        return managerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Manager not found"));
    }

    // 🔹 Create manager
    @PostMapping
    public Manager createManager(@RequestBody Manager manager) {
        if (manager.getEmail() != null) {
            manager.setEmail(manager.getEmail().trim().toLowerCase());
        }
        return managerRepository.save(manager);
    }

    // 🔹 Update manager
    @PutMapping("/{id}")
    public Manager updateManager(@PathVariable Long id, @RequestBody Manager updatedManager) {
        Manager manager = managerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Manager not found"));

        manager.setName(updatedManager.getName());
        if (updatedManager.getEmail() != null) {
            manager.setEmail(updatedManager.getEmail().trim().toLowerCase());
        }
        if (updatedManager.getPermissions() != null) {
            manager.setPermissions(updatedManager.getPermissions());
        }

        // Allow optional department/designation fields sent by frontend without failing.
        if (updatedManager.getPassword() != null && !updatedManager.getPassword().trim().isEmpty()) {
            manager.setPassword(updatedManager.getPassword());
        }

        return managerRepository.save(manager);
    }

    // 🔹 Get manager by email
    @GetMapping("/email/{email}")
    public Manager getManagerByEmail(@PathVariable String email) {
        return managerRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RuntimeException("Manager not found"));
    }


    // 🔹 Get team
    @GetMapping("/team/{managerId}")
    public List<Employee> getTeam(@PathVariable Long managerId) {
        return managerService.getMyTeam(managerId);
    }

    // 🔹 Review appraisal
    @PutMapping("/review/{id}")
    public Appraisal review(
            @PathVariable Long id,
            @RequestParam String feedback,
            @RequestParam Integer rating
    ) {
        return managerService.reviewAppraisal(id, feedback, rating);
    }
}
