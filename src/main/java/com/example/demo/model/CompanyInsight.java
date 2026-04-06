package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "company_insights")
public class CompanyInsight {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String companyName;
    private String companyWebsite;
    
    private Double glassdoorRating; // 1-5
    private Integer glassdoorReviews;
    
    private Double ambitionBoxRating; // 1-5
    private Integer ambitionBoxReviews;
    
    private String cultureDescription;
    
    @Column(columnDefinition = "TEXT")
    private String pros; // JSON or comma-separated
    
    @Column(columnDefinition = "TEXT")
    private String cons;
    
    @Column(columnDefinition = "TEXT")
    private String redFlags; // Toxic culture, poor WLB, etc.
    
    @Column(columnDefinition = "TEXT")
    private String positiveSignals;
    
    private String industry;
    private Integer companyAge;
    private String headquarters;
    
    private Integer typicalSalaryMin;
    private Integer typicalSalaryMax;
    private String salaryCurrency;
    
    private LocalDateTime lastUpdatedAt;
    private LocalDateTime createdAt = LocalDateTime.now();

    public CompanyInsight() {}
    
    public CompanyInsight(Long id, String companyName, String companyWebsite, Double glassdoorRating, Integer glassdoorReviews, Double ambitionBoxRating, Integer ambitionBoxReviews, String cultureDescription, String pros, String cons, String redFlags, String positiveSignals, String industry, Integer companyAge, String headquarters, Integer typicalSalaryMin, Integer typicalSalaryMax, String salaryCurrency, LocalDateTime lastUpdatedAt, LocalDateTime createdAt) {
        this.id = id;
        this.companyName = companyName;
        this.companyWebsite = companyWebsite;
        this.glassdoorRating = glassdoorRating;
        this.glassdoorReviews = glassdoorReviews;
        this.ambitionBoxRating = ambitionBoxRating;
        this.ambitionBoxReviews = ambitionBoxReviews;
        this.cultureDescription = cultureDescription;
        this.pros = pros;
        this.cons = cons;
        this.redFlags = redFlags;
        this.positiveSignals = positiveSignals;
        this.industry = industry;
        this.companyAge = companyAge;
        this.headquarters = headquarters;
        this.typicalSalaryMin = typicalSalaryMin;
        this.typicalSalaryMax = typicalSalaryMax;
        this.salaryCurrency = salaryCurrency;
        this.lastUpdatedAt = lastUpdatedAt;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    
    public String getCompanyWebsite() { return companyWebsite; }
    public void setCompanyWebsite(String companyWebsite) { this.companyWebsite = companyWebsite; }
    
    public Double getGlassdoorRating() { return glassdoorRating; }
    public void setGlassdoorRating(double glassdoorRating) { this.glassdoorRating = glassdoorRating; }
    
    public Integer getGlassdoorReviews() { return glassdoorReviews; }
    public void setGlassdoorReviews(int glassdoorReviews) { this.glassdoorReviews = glassdoorReviews; }
    
    public Double getAmbitionBoxRating() { return ambitionBoxRating; }
    public void setAmbitionBoxRating(double ambitionBoxRating) { this.ambitionBoxRating = ambitionBoxRating; }
    
    public Integer getAmbitionBoxReviews() { return ambitionBoxReviews; }
    public void setAmbitionBoxReviews(int ambitionBoxReviews) { this.ambitionBoxReviews = ambitionBoxReviews; }
    
    public String getCultureDescription() { return cultureDescription; }
    public void setCultureDescription(String cultureDescription) { this.cultureDescription = cultureDescription; }
    
    public String getPros() { return pros; }
    public void setPros(String pros) { this.pros = pros; }
    
    public String getCons() { return cons; }
    public void setCons(String cons) { this.cons = cons; }
    
    public String getRedFlags() { return redFlags; }
    public void setRedFlags(String redFlags) { this.redFlags = redFlags; }
    
    public String getPositiveSignals() { return positiveSignals; }
    public void setPositiveSignals(String positiveSignals) { this.positiveSignals = positiveSignals; }
    
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    
    public Integer getCompanyAge() { return companyAge; }
    public void setCompanyAge(Integer companyAge) { this.companyAge = companyAge; }
    
    public String getHeadquarters() { return headquarters; }
    public void setHeadquarters(String headquarters) { this.headquarters = headquarters; }
    
    public Integer getTypicalSalaryMin() { return typicalSalaryMin; }
    public void setTypicalSalaryMin(int typicalSalaryMin) { this.typicalSalaryMin = typicalSalaryMin; }
    
    public Integer getTypicalSalaryMax() { return typicalSalaryMax; }
    public void setTypicalSalaryMax(int typicalSalaryMax) { this.typicalSalaryMax = typicalSalaryMax; }
    
    public String getSalaryCurrency() { return salaryCurrency; }
    public void setSalaryCurrency(String salaryCurrency) { this.salaryCurrency = salaryCurrency; }
    
    public LocalDateTime getLastUpdatedAt() { return lastUpdatedAt; }
    public void setLastUpdatedAt(LocalDateTime lastUpdatedAt) { this.lastUpdatedAt = lastUpdatedAt; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
