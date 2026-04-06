package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.*;

@Entity
@Table(name = "experiences")
public class Experience {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", nullable = false)
    private CandidateProfile profile;
    
    private String companyName;
    private String jobTitle;
    private String industry;
    
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isCurrentRole;
    
    private String location;
    private String employmentType; // Full-time, Contract, etc.
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "experience_achievements", joinColumns = @JoinColumn(name = "experience_id"))
    @Column(columnDefinition = "TEXT")
    private List<String> achievements = new ArrayList<>();
    
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "experience_skills", joinColumns = @JoinColumn(name = "experience_id"))
    @Column(name = "skill")
    private List<String> skillsUsed = new ArrayList<>();
    
    private Integer durationMonths;
    
    private LocalDate createdAt;
    
    @PostLoad
    public void calculateDuration() {
        if (startDate != null) {
            LocalDate end = endDate != null ? endDate : LocalDate.now();
            durationMonths = (int) java.time.temporal.ChronoUnit.MONTHS.between(startDate, end);
        }
    }

    public Experience() {}
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public CandidateProfile getProfile() { return profile; }
    public void setProfile(CandidateProfile profile) { this.profile = profile; }
    
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    
    public Boolean getIsCurrentRole() { return isCurrentRole; }
    public void setIsCurrentRole(Boolean isCurrentRole) { this.isCurrentRole = isCurrentRole; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public String getEmploymentType() { return employmentType; }
    public void setEmploymentType(String employmentType) { this.employmentType = employmentType; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public List<String> getAchievements() { return achievements; }
    public void setAchievements(List<String> achievements) { this.achievements = achievements; }
    
    public List<String> getSkillsUsed() { return skillsUsed; }
    public void setSkillsUsed(List<String> skillsUsed) { this.skillsUsed = skillsUsed; }
    
    public Integer getDurationMonths() { return durationMonths; }
    public void setDurationMonths(Integer durationMonths) { this.durationMonths = durationMonths; }
    
    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }
}
