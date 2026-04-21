package com.example.appraisal_system.service;

import com.example.appraisal_system.entity.*;
import com.example.appraisal_system.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SelfEvaluationService {

    @Autowired
    private SelfEvaluationRepository repository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AppraisalCycleRepository cycleRepository;

    @Autowired
    private EmailService emailService;

    // SAVE (DRAFT)
    public SelfEvaluation saveDraft(Long empId, Long cycleId, SelfEvaluation evaluation) {

        Employee employee = employeeRepository.findById(empId).orElseThrow();
        AppraisalCycle cycle = cycleRepository.findById(cycleId).orElseThrow();
        SelfEvaluation existingEvaluation =
                repository.findFirstByEmployeeIdAndCycleIdOrderByIdDesc(empId, cycleId);

        SelfEvaluation evaluationToSave = existingEvaluation != null ? existingEvaluation : evaluation;
        evaluationToSave.setAchievements(evaluation.getAchievements());
        evaluationToSave.setImprovements(evaluation.getImprovements());
        evaluationToSave.setOrganizationWork(evaluation.getOrganizationWork());
        evaluationToSave.setSkills(evaluation.getSkills());
        evaluationToSave.setEmployee(employee);
        evaluationToSave.setEmployeeName(employee.getName());
        evaluationToSave.setCycle(cycle);
        evaluationToSave.setStatus("DRAFT");

        return repository.save(evaluationToSave);
    }

    // SUBMIT
    public SelfEvaluation submitEvaluation(Long id) {

        SelfEvaluation evaluation = repository.findById(id).orElseThrow();

        evaluation.setStatus("SUBMITTED");

        SelfEvaluation savedEvaluation = repository.save(evaluation);

        // Notify Manager via Email
        emailService.sendSelfAppraisalSubmittedEmail(savedEvaluation);

        return savedEvaluation;
    }

    // GET BY EMPLOYEE
    public List<SelfEvaluation> getByEmployee(Long empId) {
        return repository.findByEmployeeId(empId);
    }

    // GET BY CYCLE
    public List<SelfEvaluation> getByCycle(Long cycleId) {
        return repository.findByCycleId(cycleId);
    }

    // DELETE
    public void deleteEvaluation(Long id) {
        repository.deleteById(id);
    }
}
