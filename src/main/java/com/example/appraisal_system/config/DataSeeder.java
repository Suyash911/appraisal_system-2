package com.example.appraisal_system.config;

import com.example.appraisal_system.entity.Appraisal;
import com.example.appraisal_system.entity.Employee;
import com.example.appraisal_system.entity.Manager;
import com.example.appraisal_system.entity.Role;
import com.example.appraisal_system.entity.Status;
import com.example.appraisal_system.repository.AppraisalRepository;
import com.example.appraisal_system.repository.EmployeeRepository;
import com.example.appraisal_system.repository.ManagerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedDefaultEmployee(EmployeeRepository employeeRepository, ManagerRepository managerRepository, AppraisalRepository appraisalRepository) {
        return args -> {
            String managerEmail = "manager@example.com";
            String defaultEmail = "employee@example.com";
            String hrEmail = "hr@example.com";

            Manager manager = managerRepository.findByEmailIgnoreCase(managerEmail).orElseGet(() -> {
                Manager created = new Manager();
                created.setName("Default Manager");
                created.setEmail(managerEmail);
                created.setPassword("password123");
                created.setPermissions("TEAM_READ,APPRAISAL_REVIEW,GOAL_WRITE");
                return managerRepository.save(created);
            });

            if (manager.getPassword() == null || manager.getPassword().isBlank()) {
                manager.setPassword("password123");
                manager.setPermissions("TEAM_READ,APPRAISAL_REVIEW,GOAL_WRITE");
                manager = managerRepository.save(manager);
            }

            if (employeeRepository.findByEmailIgnoreCase(defaultEmail).isPresent()) {
                Employee employee = employeeRepository.findByEmailIgnoreCase(defaultEmail).orElse(null);
                if (employee != null && employee.getManager() == null) {
                    employee.setManager(manager);
                    employee.setManagerName(manager.getName());
                    employeeRepository.save(employee);
                }
            } else {
                Employee employee = new Employee();
                employee.setName("Default Employee");
                employee.setEmail(defaultEmail);
                employee.setPassword("password123");
                employee.setDepartment("Engineering");
                employee.setDesignation("Software Engineer");
                employee.setManager(manager);
                employee.setManagerName(manager.getName());
                employee.setRole(Role.EMPLOYEE);
                employee.setPermissions("SELF_EVALUATION_READ,SELF_EVALUATION_WRITE,GOAL_READ");

                employeeRepository.save(employee);
            }

            if (employeeRepository.findByEmailIgnoreCase("sarah.chen@performos.com").isEmpty()) {
                Employee sarah = new Employee();
                sarah.setName("Sarah Chen");
                sarah.setEmail("sarah.chen@performos.com");
                sarah.setPassword("password123");
                sarah.setDepartment("Engineering");
                sarah.setDesignation("Software Engineer");
                sarah.setManager(manager);
                sarah.setManagerName(manager.getName());
                sarah.setRole(Role.EMPLOYEE);
                sarah.setPermissions("SELF_EVALUATION_READ,SELF_EVALUATION_WRITE,GOAL_READ");
                employeeRepository.save(sarah);
            }

            if (employeeRepository.findByEmailIgnoreCase("raj.patel@performos.com").isEmpty()) {
                Employee raj = new Employee();
                raj.setName("Raj Patel");
                raj.setEmail("raj.patel@performos.com");
                raj.setPassword("password123");
                raj.setDepartment("Engineering");
                raj.setDesignation("Software Engineer");
                raj.setManager(manager);
                raj.setManagerName(manager.getName());
                raj.setRole(Role.EMPLOYEE);
                raj.setPermissions("SELF_EVALUATION_READ,SELF_EVALUATION_WRITE,GOAL_READ");
                employeeRepository.save(raj);
            }

            Employee defaultEmployee = employeeRepository.findByEmailIgnoreCase(defaultEmail).orElse(null);
            if (defaultEmployee != null && appraisalRepository.findByEmployeeId(defaultEmployee.getId()).isEmpty()) {
                Appraisal appraisal = new Appraisal();
                appraisal.setEmployee(defaultEmployee);
                appraisal.setSelfReview("Achievements: Delivered core employee workflow and self-appraisal integration.\n\nImprovements: Continue refining cross-team communication and review cadence.\n\nSkills: Strong in React, backend integration, and data mapping.\n\nOrganizational Work: Supported team onboarding and documentation updates.");
                appraisal.setStatus(Status.SUBMITTED);
                appraisalRepository.save(appraisal);
            }

            if (employeeRepository.findByEmailIgnoreCase(hrEmail).isPresent()) {
                return;
            }

            Employee hr = new Employee();
            hr.setName("Default HR");
            hr.setEmail(hrEmail);
            hr.setPassword("hr123");
            hr.setDepartment("Human Resources");
            hr.setDesignation("HR Admin");
            hr.setRole(Role.HR);
            hr.setPermissions("HR_ASSIGN_USER,USER_READ,USER_WRITE");
            employeeRepository.save(hr);
        };
    }
}
