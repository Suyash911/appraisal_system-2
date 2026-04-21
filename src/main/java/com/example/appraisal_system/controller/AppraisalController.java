package com.example.appraisal_system.controller;

import com.example.appraisal_system.entity.Appraisal;
import com.example.appraisal_system.service.AppraisalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/appraisals")
@CrossOrigin
public class AppraisalController {

    @Autowired
    private AppraisalService appraisalService;

    @PostMapping("/employee/{employeeId}")
    public Appraisal createAppraisal(@PathVariable Long employeeId, @RequestBody Appraisal appraisal) {
        return appraisalService.createAppraisal(employeeId, appraisal);
    }

    @GetMapping
    public List<Appraisal> getAll() {
        return appraisalService.getAll();
    }

    @GetMapping("/employee/{employeeId}")
    public List<Appraisal> getByEmployee(@PathVariable Long employeeId) {
        return appraisalService.getByEmployee(employeeId);
    }

    @GetMapping("/{id}")
    public Appraisal getById(@PathVariable Long id) {
        return appraisalService.getById(id);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        appraisalService.delete(id);
        return "Appraisal deleted successfully!";
    }

    @PutMapping("/hr/{id}/review")
    public Appraisal submitHrReview(@PathVariable Long id, @RequestParam String comment) {
        return appraisalService.submitHrReview(id, comment);
    }
}
