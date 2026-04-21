package com.example.appraisal_system.service;

import com.example.appraisal_system.entity.Appraisal;
import com.example.appraisal_system.entity.Employee;
import com.example.appraisal_system.entity.Status;
import com.example.appraisal_system.repository.AppraisalRepository;
import com.example.appraisal_system.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AppraisalService {

    @Autowired
    private AppraisalRepository appraisalRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    public Appraisal createAppraisal(Long employeeId, Appraisal payload) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        if (employee.getManager() == null) {
            throw new RuntimeException("No manager assigned for this employee");
        }

        Appraisal appraisal = appraisalRepository.findByEmployeeIdOrderByIdDesc(employeeId)
                .stream()
                .filter(existing -> existing.getStatus() == Status.SUBMITTED)
                .findFirst()
                .orElseGet(Appraisal::new);

        appraisal.setEmployee(employee);
        appraisal.setManager(employee.getManager());
        appraisal.setSelfReview(payload.getSelfReview());
        appraisal.setAchievements(payload.getAchievements());
        appraisal.setImprovements(payload.getImprovements());
        appraisal.setSkills(payload.getSkills());
        appraisal.setOrganizationWork(payload.getOrganizationWork());
        appraisal.setSelfRating(payload.getSelfRating());
        appraisal.setStatus(Status.SUBMITTED);

        if (appraisal.getId() == null) {
            appraisal.setManagerFeedback(null);
            appraisal.setRating(null);
        }

        return appraisalRepository.save(appraisal);
    }

    public List<Appraisal> getAll() {
        return appraisalRepository.findAll();
    }

    public List<Appraisal> getByEmployee(Long employeeId) {
        return appraisalRepository.findByEmployeeId(employeeId);
    }

    public Appraisal getById(Long id) {
        return appraisalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appraisal not found"));
    }

    public void delete(Long id) {
        appraisalRepository.deleteById(id);
    }

    public Appraisal submitHrReview(Long appraisalId, String hrComment) {
        Appraisal appraisal = appraisalRepository.findById(appraisalId)
                .orElseThrow(() -> new RuntimeException("Appraisal not found"));

        appraisal.setHrComment(hrComment);
        appraisal.setHrReviewedAt(System.currentTimeMillis());

        return appraisalRepository.save(appraisal);
    }
}
