package com.example.appraisal_system.repository;

import com.example.appraisal_system.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // ✅ Existing (KEEP)
    List<Employee> findByManagerId(Long managerId);

    // ✅ ADD THIS (REQUIRED FOR LOGIN)
    Optional<Employee> findByEmail(String email);

    Optional<Employee> findByEmailIgnoreCase(String email);

    List<Employee> findAllByEmailIgnoreCase(String email);
}
