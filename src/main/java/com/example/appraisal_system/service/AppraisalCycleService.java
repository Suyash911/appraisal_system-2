package com.example.appraisal_system.service;

import com.example.appraisal_system.entity.AppraisalCycle;
import com.example.appraisal_system.repository.AppraisalCycleRepository;
import com.example.appraisal_system.repository.EmployeeRepository;
import com.example.appraisal_system.repository.ManagerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AppraisalCycleService {

    @Autowired
    private AppraisalCycleRepository repository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ManagerRepository managerRepository;

    @Autowired
    private EmailService emailService;

    // Create
    public AppraisalCycle createCycle(AppraisalCycle cycle) {
        AppraisalCycle savedCycle = repository.save(cycle);

        // Broadcast email to all employees and managers
        emailService.sendAppraisalCycleReleasedEmail(
                savedCycle,
                employeeRepository.findAll(),
                managerRepository.findAll()
        );

        return savedCycle;
    }

    // Get All
    public List<AppraisalCycle> getAllCycles() {
        return repository.findAll();
    }

    // Get By ID
    public AppraisalCycle getCycleById(Long id) {
        return repository.findById(id).orElse(null);
    }

    // Update
    public AppraisalCycle updateCycle(Long id, AppraisalCycle updatedCycle) {
        AppraisalCycle cycle = repository.findById(id).orElseThrow();

        cycle.setName(updatedCycle.getName());
        cycle.setStartDate(updatedCycle.getStartDate());
        cycle.setEndDate(updatedCycle.getEndDate());
        cycle.setStatus(updatedCycle.getStatus());

        return repository.save(cycle);
    }

    // Delete
    public void deleteCycle(Long id) {
        repository.deleteById(id);
    }
}