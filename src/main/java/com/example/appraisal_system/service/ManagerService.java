package com.example.appraisal_system.service;

import com.example.appraisal_system.entity.*;
import com.example.appraisal_system.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ManagerService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ManagerRepository managerRepository;

    @Autowired
    private AppraisalRepository appraisalRepository;

    // Get employees under manager
    public List<Employee> getMyTeam(Long managerId) {
        return employeeRepository.findByManagerId(managerId);
    }

    // Review appraisal
    public Appraisal reviewAppraisal(Long appraisalId, String feedback, Integer rating) {

        Appraisal appraisal = appraisalRepository.findById(appraisalId)
                .orElseThrow(() -> new RuntimeException("Appraisal not found"));

        if (appraisal.getStatus() != Status.SUBMITTED) {
            throw new RuntimeException("Already reviewed");
        }

        appraisal.setManagerFeedback(feedback);
        appraisal.setRating(rating);
        appraisal.setStatus(Status.REVIEWED);

        return appraisalRepository.save(appraisal);
    }
}