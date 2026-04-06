package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProfileGenerationService {
    
    @Autowired private CandidateProfileRepository profileRepository;
    @Autowired private ExperienceRepository experienceRepository;
    @Autowired private EducationRepository educationRepository;
    @Autowired private SkillRepository skillRepository;
    @Autowired private ParsedCvVersionRepository cvVersionRepository;
    
    /**
     * Generate base CV summary from parsed experiences and skills
     */
    public String generateBaseCvSummary(Long profileId) {
        CandidateProfile profile = profileRepository.findById(profileId).orElseThrow();
        List<Experience> experiences = experienceRepository.findByProfileId(profileId);
        List<Skill> skills = skillRepository.findByProfileId(profileId);
        
        StringBuilder summary = new StringBuilder();
        
        // Extract primary domain expertise
        String primaryDomain = detectPrimaryDomain(experiences);
        Integer totalYears = calculateTotalYears(experiences);
        
        // Build summary statement
        if (totalYears != null && totalYears > 0) {
            profile.setYearOfExperience(totalYears);
            summary.append("Experienced ").append(primaryDomain).append(" professional with ")
                   .append(totalYears).append("+ years in industry.");
        }
        
        // List core competencies
        List<String> coreSkills = skills.stream()
            .filter(s -> s.getIsCoreSkill() != null && s.getIsCoreSkill())
            .map(Skill::getSkillName)
            .collect(Collectors.toList());
        
        if (!coreSkills.isEmpty()) {
            summary.append("\nCore Competencies: ").append(String.join(", ", coreSkills.stream().limit(10).collect(Collectors.toList())));
        }
        
        // Add key achievements
        List<String> topAchievements = experiences.stream()
            .flatMap(e -> e.getAchievements().stream())
            .filter(a -> !a.isEmpty())
            .limit(5)
            .collect(Collectors.toList());
        
        if (!topAchievements.isEmpty()) {
            summary.append("\nKey Achievements:\n");
            topAchievements.forEach(a -> summary.append("• ").append(a).append("\n"));
        }
        
        profile.setBaseCvSummary(summary.toString());
        profileRepository.save(profile);
        
        return summary.toString();
    }
    
    /**
     * Detect primary domain/title from experience history
     */
    private String detectPrimaryDomain(List<Experience> experiences) {
        Map<String, Integer> jobTitleFrequency = new HashMap<>();
        
        for (Experience exp : experiences) {
            if (exp.getJobTitle() != null) {
                String[] titleParts = exp.getJobTitle().split(" & | / | - ");
                for (String part : titleParts) {
                    part = part.trim();
                    if (!part.isEmpty()) {
                        jobTitleFrequency.put(part, jobTitleFrequency.getOrDefault(part, 0) + 1);
                    }
                }
            }
        }
        
        return jobTitleFrequency.entrySet().stream()
            .max(Comparator.comparingInt(Map.Entry::getValue))
            .map(Map.Entry::getKey)
            .orElse("Professional");
    }
    
    /**
     * Calculate total years of experience
     */
    private Integer calculateTotalYears(List<Experience> experiences) {
        if (experiences.isEmpty()) return 0;
        
        int totalMonths = experiences.stream()
            .mapToInt(e -> e.getDurationMonths() != null ? e.getDurationMonths() : 0)
            .sum();
        
        return totalMonths / 12;
    }
    
    /**
     * Mark a CV version as the base CV
     */
    public ParsedCvVersion setAsBaseCv(Long profileId, Long cvVersionId) {
        // Unmark all other versions
        List<ParsedCvVersion> allVersions = cvVersionRepository.findByProfileId(profileId);
        for (ParsedCvVersion cv : allVersions) {
            cv.setIsBaseCv(false);
            cvVersionRepository.save(cv);
        }
        
        // Mark target as base
        ParsedCvVersion baseCv = cvVersionRepository.findById(cvVersionId).orElseThrow();
        baseCv.setIsBaseCv(true);
        cvVersionRepository.save(baseCv);
        
        return baseCv;
    }
    
    /**
     * Get complete profile summary for display
     */
    @Transactional
    public Map<String, Object> getProfileSummary(Long profileId) {
        CandidateProfile profile = profileRepository.findById(profileId).orElseThrow();
        List<Experience> experiences = experienceRepository.findByProfileId(profileId);
        List<Education> educations = educationRepository.findByProfileId(profileId);
        List<Skill> skills = skillRepository.findByProfileId(profileId);
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("profile", profile);
        summary.put("baseCvSummary", profile.getBaseCvSummary());
        summary.put("experiences", experiences);
        summary.put("educations", educations);
        summary.put("skills", skills);
        summary.put("totalYears", profile.getYearOfExperience());
        
        return summary;
    }
}
