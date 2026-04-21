package com.example.appraisal_system.entity;

import jakarta.persistence.*;

@Entity
public class Appraisal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Employee employee;

    @ManyToOne
    private Manager manager;

    @Lob
    private String selfReview;

    @Lob
    private String achievements;

    @Lob
    private String improvements;

    @Lob
    private String skills;

    @Lob
    private String organizationWork;

    @Lob
    private String managerFeedback;
    private Integer rating;
    private Integer selfRating;

    @Enumerated(EnumType.STRING)
    private Status status;

    @Lob
    private String hrComment;

    private Long hrReviewedAt;

    private String createdAt = java.time.LocalDate.now().toString();

    public Appraisal() {}

    public Long getId() { return id; }

    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }

    public Manager getManager() { return manager; }
    public void setManager(Manager manager) { this.manager = manager; }

    public String getSelfReview() { return selfReview; }
    public void setSelfReview(String selfReview) { this.selfReview = selfReview; }

    public String getAchievements() { return achievements; }
    public void setAchievements(String achievements) { this.achievements = achievements; }

    public String getImprovements() { return improvements; }
    public void setImprovements(String improvements) { this.improvements = improvements; }

    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }

    public String getOrganizationWork() { return organizationWork; }
    public void setOrganizationWork(String organizationWork) { this.organizationWork = organizationWork; }

    public String getManagerFeedback() { return managerFeedback; }
    public void setManagerFeedback(String managerFeedback) { this.managerFeedback = managerFeedback; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public Integer getSelfRating() { return selfRating; }
    public void setSelfRating(Integer selfRating) { this.selfRating = selfRating; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getHrComment() { return hrComment; }
    public void setHrComment(String hrComment) { this.hrComment = hrComment; }

    public Long getHrReviewedAt() { return hrReviewedAt; }
    public void setHrReviewedAt(Long hrReviewedAt) { this.hrReviewedAt = hrReviewedAt; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}