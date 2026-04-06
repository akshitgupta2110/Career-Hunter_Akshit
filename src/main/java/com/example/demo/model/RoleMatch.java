package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "role_matches")
public class RoleMatch {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", nullable = false)
    private CandidateProfile profile;
    
    private String roleTitle;
    private String roleDescription;
    private String industry;
    
    private String bucket; // SWEET_SPOT, ADJACENT, AVOID, POSSIBLE
    
    private Double matchPercentage; // 0-100
    
    @Column(columnDefinition = "TEXT")
    private String matchReasoning;
    
    @Column(columnDefinition = "TEXT")
    private String skillGaps;
    
    @Column(columnDefinition = "TEXT")
    private String upskillRecommendations;
    
    private Integer expectedSalaryMin;
    private Integer expectedSalaryMax;
    private String salaryCurrency;
    
    private LocalDateTime generatedAt;

    public RoleMatch() {}
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public CandidateProfile getProfile() { return profile; }
    public void setProfile(CandidateProfile profile) { this.profile = profile; }
    
    public String getRoleTitle() { return roleTitle; }
    public void setRoleTitle(String roleTitle) { this.roleTitle = roleTitle; }
    
    public String getRoleDescription() { return roleDescription; }
    public void setRoleDescription(String roleDescription) { this.roleDescription = roleDescription; }
    
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    
    public String getBucket() { return bucket; }
    public void setBucket(String bucket) { this.bucket = bucket; }
    
    public Double getMatchPercentage() { return matchPercentage; }
    public void setMatchPercentage(Double matchPercentage) { this.matchPercentage = matchPercentage; }
    
    public String getMatchReasoning() { return matchReasoning; }
    public void setMatchReasoning(String matchReasoning) { this.matchReasoning = matchReasoning; }
    
    public String getSkillGaps() { return skillGaps; }
    public void setSkillGaps(String skillGaps) { this.skillGaps = skillGaps; }
    
    public String getUpskillRecommendations() { return upskillRecommendations; }
    public void setUpskillRecommendations(String upskillRecommendations) { this.upskillRecommendations = upskillRecommendations; }
    
    public Integer getExpectedSalaryMin() { return expectedSalaryMin; }
    public void setExpectedSalaryMin(Integer expectedSalaryMin) { this.expectedSalaryMin = expectedSalaryMin; }
    
    public Integer getExpectedSalaryMax() { return expectedSalaryMax; }
    public void setExpectedSalaryMax(Integer expectedSalaryMax) { this.expectedSalaryMax = expectedSalaryMax; }
    
    public String getSalaryCurrency() { return salaryCurrency; }
    public void setSalaryCurrency(String salaryCurrency) { this.salaryCurrency = salaryCurrency; }
    
    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }
}
