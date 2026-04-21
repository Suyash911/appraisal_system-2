package com.example.appraisal_system.repository;

import com.example.appraisal_system.entity.SelfEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SelfEvaluationRepository extends JpaRepository<SelfEvaluation, Long> {

    List<SelfEvaluation> findByEmployeeId(Long employeeId);

    List<SelfEvaluation> findByCycleId(Long cycleId);

    SelfEvaluation findFirstByEmployeeIdAndCycleIdOrderByIdDesc(Long employeeId, Long cycleId);
}
