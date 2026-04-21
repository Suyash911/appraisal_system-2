package com.example.appraisal_system.repository;

import com.example.appraisal_system.entity.Manager;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ManagerRepository extends JpaRepository<Manager, Long> {
    List<Manager> findAllByEmailIgnoreCase(String email);
    Optional<Manager> findByEmailIgnoreCase(String email);
}
