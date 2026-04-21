package com.example.appraisal_system.service;

import com.example.appraisal_system.entity.Employee;
import com.example.appraisal_system.entity.Manager;
import com.example.appraisal_system.repository.EmployeeRepository;
import com.example.appraisal_system.repository.ManagerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ManagerRepository managerRepository;

    // Create Employee
    public Employee saveEmployee(Employee employee) {
        employee.setEmail(normalizeEmail(employee.getEmail()));

        if (employee.getManager() != null && employee.getManager().getId() != null) {

            Manager manager = managerRepository.findById(employee.getManager().getId())
                    .orElseThrow(() -> new RuntimeException("Manager not found"));

            employee.setManager(manager);
        }

        return employeeRepository.save(employee);
    }

    // Get All Employees
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    // Get Employee by ID
    public Optional<Employee> getEmployeeById(Long id) {
        return employeeRepository.findById(id);
    }

    // Update Employee
    public Employee updateEmployee(Long id, Employee updatedEmployee) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        employee.setName(updatedEmployee.getName());
        employee.setEmail(normalizeEmail(updatedEmployee.getEmail()));
        employee.setDepartment(updatedEmployee.getDepartment());
        employee.setDesignation(updatedEmployee.getDesignation());

        if (updatedEmployee.getManager() != null && updatedEmployee.getManager().getId() != null) {

            Manager manager = managerRepository.findById(updatedEmployee.getManager().getId())
                    .orElseThrow(() -> new RuntimeException("Manager not found"));

            employee.setManager(manager);
        }

        return employeeRepository.save(employee);
    }

    // Delete Employee
    public void deleteEmployee(Long id) {
        employeeRepository.deleteById(id);
    }

    private String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }
        return email.trim().toLowerCase();
    }
}
