package com.example.appraisal_system.repository;

import com.example.appraisal_system.entity.Appraisal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppraisalRepository extends JpaRepository<Appraisal, Long> {
    List<Appraisal> findByEmployeeId(Long employeeId);
    List<Appraisal> findByEmployeeIdOrderByIdDesc(Long employeeId);
}
