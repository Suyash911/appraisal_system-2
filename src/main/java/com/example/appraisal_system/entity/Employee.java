package com.example.appraisal_system.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "employees")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private String department;
    private String designation;

    // ✅ ADD THIS (role-based login)
    @Enumerated(EnumType.STRING)
    private Role role;

    @Column(length = 1000)
    private String permissions;

    // ✅ Existing relation (KEEP)
    @ManyToOne
    @JoinColumn(name = "manager_id")
    private Manager manager;

    // ✅ Existing field (KEEP)
    private String managerName;

    // Constructors
    public Employee() {}

    public Employee(Long id, String name, String email, String password,
                    String department, String designation,
                    String managerName, Role role, String permissions) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.department = department;
        this.designation = designation;
        this.managerName = managerName;
        this.role = role;
        this.permissions = permissions;
    }

    // Getters & Setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    // ✅ NEW
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    // ✅ NEW
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getPermissions() { return permissions; }
    public void setPermissions(String permissions) { this.permissions = permissions; }

    // ✅ Manager object
    public Manager getManager() { return manager; }

    public void setManager(Manager manager) {
        this.manager = manager;

        // 🔥 Keep sync
        if (manager != null) {
            this.managerName = manager.getName();
        }
    }

    // ✅ Old field
    public String getManagerName() { return managerName; }

    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }
}
