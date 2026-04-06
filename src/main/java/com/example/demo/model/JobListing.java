package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "job_listings")
public class JobListing {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String externalJobId; // From job board API
    private String source; // LinkedIn, Indeed, Naukri, etc.
    
    private String jobTitle;
    @Column(columnDefinition = "TEXT")
    private String jobDescription;
    
    private String companyName;
    private String companyLogo;
    private Double companyRating; // From Glassdoor, etc.
    
    private String jobLocation;
    private String jobCountry;
    private Boolean isRemote;
    private Boolean isHybrid;
    
    private String employmentType; // Full-time, Contract, etc.
    private String experienceLevel; // Entry, Mid, Senior
    
    private Integer salaryMin;
    private Integer salaryMax;
    private String salaryCurrency;
    
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "job_skills", joinColumns = @JoinColumn(name = "job_id"))
    @Column(name = "skill")
    private List<String> requiredSkills = new ArrayList<>();
    
    @Column(columnDefinition = "TEXT")
    private String companyDescription;
    
    private String companyIndustry;
    private Integer companySize;
    
    private LocalDate postedDate;
    private LocalDate expiryDate;
    
    private String jobUrl;
    private LocalDateTime lastScrapedAt;
    
    @OneToMany(mappedBy = "jobListing", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<JobApplication> applications = new ArrayList<>();
    
    private LocalDateTime createdAt = LocalDateTime.now();

    public JobListing() {}
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getExternalJobId() { return externalJobId; }
    public void setExternalJobId(String externalJobId) { this.externalJobId = externalJobId; }
    
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    
    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }
    
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    
    public String getCompanyLogo() { return companyLogo; }
    public void setCompanyLogo(String companyLogo) { this.companyLogo = companyLogo; }
    
    public Double getCompanyRating() { return companyRating; }
    public void setCompanyRating(Double companyRating) { this.companyRating = companyRating; }
    
    public String getJobLocation() { return jobLocation; }
    public void setJobLocation(String jobLocation) { this.jobLocation = jobLocation; }
    
    public String getJobCountry() { return jobCountry; }
    public void setJobCountry(String jobCountry) { this.jobCountry = jobCountry; }
    
    public Boolean getIsRemote() { return isRemote; }
    public void setIsRemote(Boolean isRemote) { this.isRemote = isRemote; }
    
    public Boolean getIsHybrid() { return isHybrid; }
    public void setIsHybrid(Boolean isHybrid) { this.isHybrid = isHybrid; }
    
    public String getEmploymentType() { return employmentType; }
    public void setEmploymentType(String employmentType) { this.employmentType = employmentType; }
    
    public String getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(String experienceLevel) { this.experienceLevel = experienceLevel; }
    
    public Integer getSalaryMin() { return salaryMin; }
    public void setSalaryMin(Integer salaryMin) { this.salaryMin = salaryMin; }
    
    public Integer getSalaryMax() { return salaryMax; }
    public void setSalaryMax(Integer salaryMax) { this.salaryMax = salaryMax; }
    
    public String getSalaryCurrency() { return salaryCurrency; }
    public void setSalaryCurrency(String salaryCurrency) { this.salaryCurrency = salaryCurrency; }
    
    public List<String> getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(List<String> requiredSkills) { this.requiredSkills = requiredSkills; }
    
    public String getCompanyDescription() { return companyDescription; }
    public void setCompanyDescription(String companyDescription) { this.companyDescription = companyDescription; }
    
    public String getCompanyIndustry() { return companyIndustry; }
    public void setCompanyIndustry(String companyIndustry) { this.companyIndustry = companyIndustry; }
    
    public Integer getCompanySize() { return companySize; }
    public void setCompanySize(Integer companySize) { this.companySize = companySize; }
    
    public LocalDate getPostedDate() { return postedDate; }
    public void setPostedDate(LocalDate postedDate) { this.postedDate = postedDate; }
    
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    
    public String getJobUrl() { return jobUrl; }
    public void setJobUrl(String jobUrl) { this.jobUrl = jobUrl; }
    
    public LocalDateTime getLastScrapedAt() { return lastScrapedAt; }
    public void setLastScrapedAt(LocalDateTime lastScrapedAt) { this.lastScrapedAt = lastScrapedAt; }
    
    public List<JobApplication> getApplications() { return applications; }
    public void setApplications(List<JobApplication> applications) { this.applications = applications; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
