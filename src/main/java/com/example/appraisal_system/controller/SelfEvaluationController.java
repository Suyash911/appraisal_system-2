package com.example.appraisal_system.controller;

import com.example.appraisal_system.entity.SelfEvaluation;
import com.example.appraisal_system.service.SelfEvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/evaluations")
public class SelfEvaluationController {

    @Autowired
    private SelfEvaluationService service;

    // SAVE DRAFT
    @PostMapping("/employee/{empId}/cycle/{cycleId}")
    public SelfEvaluation saveDraft(@PathVariable Long empId,
                                    @PathVariable Long cycleId,
                                    @RequestBody SelfEvaluation evaluation) {
        return service.saveDraft(empId, cycleId, evaluation);
    }

    // SUBMIT
    @PutMapping("/submit/{id}")
    public SelfEvaluation submit(@PathVariable Long id) {
        return service.submitEvaluation(id);
    }

    // GET BY EMPLOYEE
    @GetMapping("/employee/{empId}")
    public List<SelfEvaluation> getByEmployee(@PathVariable Long empId) {
        return service.getByEmployee(empId);
    }

    // GET BY CYCLE
    @GetMapping("/cycle/{cycleId}")
    public List<SelfEvaluation> getByCycle(@PathVariable Long cycleId) {
        return service.getByCycle(cycleId);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteEvaluation(id);
        return "Evaluation deleted successfully!";
    }
}
