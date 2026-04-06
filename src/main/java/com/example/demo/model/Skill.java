package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "skills")
public class Skill {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", nullable = false)
    private CandidateProfile profile;
    
    private String skillName;
    private String skillCategory; // Technical, Soft, Domain, Tool, etc.
    
    private String proficiencyLevel; // BEGINNER, INTERMEDIATE, ADVANCED, EXPERT
    
    private Integer yearsOfExperience;
    private Integer endorsements; // LinkedIn-style
    
    private Boolean isCoreSkill; // High relevance to career
    
    private String normalizedName; // Standardized form (e.g., "Java 17" -> "java")

    public Skill() {}
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public CandidateProfile getProfile() { return profile; }
    public void setProfile(CandidateProfile profile) { this.profile = profile; }
    
    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }
    
    public String getSkillCategory() { return skillCategory; }
    public void setSkillCategory(String skillCategory) { this.skillCategory = skillCategory; }
    
    public String getProficiencyLevel() { return proficiencyLevel; }
    public void setProficiencyLevel(String proficiencyLevel) { this.proficiencyLevel = proficiencyLevel; }
    
    public Integer getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Integer yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
    
    public Integer getEndorsements() { return endorsements; }
    public void setEndorsements(Integer endorsements) { this.endorsements = endorsements; }
    
    public Boolean getIsCoreSkill() { return isCoreSkill; }
    public void setIsCoreSkill(Boolean isCoreSkill) { this.isCoreSkill = isCoreSkill; }
    
    public String getNormalizedName() { return normalizedName; }
    public void setNormalizedName(String normalizedName) { this.normalizedName = normalizedName; }
}
