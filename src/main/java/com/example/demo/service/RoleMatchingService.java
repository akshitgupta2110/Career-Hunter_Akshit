package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RoleMatchingService {
    
    @Autowired private RoleMatchRepository roleMatchRepository;
    @Autowired private SkillRepository skillRepository;
    @Autowired private ExperienceRepository experienceRepository;
    
    // Predefined role profiles for matching
    private static final List<RoleProfile> ROLE_PROFILES = Arrays.asList(
        new RoleProfile("Senior Manager - BTL Marketing", "Marketing & Operations", 
            Arrays.asList("BTL", "Events", "Brand Activation", "Vendor Management", "Client Servicing"),
            "15+", "₹25-35 LPA"),
        new RoleProfile("Deputy General Manager - Marketing Operations", "Marketing & Operations",
            Arrays.asList("Operations", "Marketing", "Budget Management", "Team Leadership"),
            "12+", "₹22-30 LPA"),
        new RoleProfile("AVP - Client Servicing", "Agency & Client Services",
            Arrays.asList("Client Management", "Communication", "Project Management", "Presentations"),
            "10+", "₹18-25 LPA"),
        new RoleProfile("Regional Marketing Manager", "Consumer & D2C",
            Arrays.asList("Regional Expansion", "Marketing", "Vendor Ops", "Scaling"),
            "8+", "₹18-24 LPA"),
        new RoleProfile("Head of Field Marketing", "FMCG & Consumer",
            Arrays.asList("Field Execution", "Sales Support", "On-ground", "Retail"),
            "10+", "₹20-28 LPA"),
        new RoleProfile("Performance Marketing Manager", "Digital Marketing",
            Arrays.asList("Digital", "SEO", "PPC", "Analytics", "ROI Optimization"),
            "5+", "₹15-22 LPA"),
        new RoleProfile("Brand Manager", "Brand Management",
            Arrays.asList("Brand Strategy", "Product", "Consumer Insights", "Positioning"),
            "8+", "₹18-25 LPA")
    );
    
    /**
     * Generate role matches for a candidate
     */
    public List<RoleMatch> generateRoleMatches(Long profileId) {
        CandidateProfile profile = new CandidateProfile();
        profile.setId(profileId);
        
        List<Skill> candidateSkills = skillRepository.findByProfileId(profileId);
        List<Experience> experiences = experienceRepository.findByProfileId(profileId);
        
        Set<String> skillSet = candidateSkills.stream()
            .map(Skill::getNormalizedName)
            .collect(Collectors.toSet());
        
        Integer totalYears = calculateTotalExperience(experiences);
        String primaryDomain = extractPrimaryDomain(experiences);
        
        List<RoleMatch> matches = new ArrayList<>();
        
        for (RoleProfile roleProfile : ROLE_PROFILES) {
            RoleMatch match = evaluateRoleMatch(profileId, roleProfile, skillSet, totalYears, primaryDomain);
            if (match != null) {
                matches.add(roleMatchRepository.save(match));
            }
        }
        
        return matches.stream()
            .sorted(Comparator.comparingDouble(RoleMatch::getMatchPercentage).reversed())
            .collect(Collectors.toList());
    }
    
    /**
     * Evaluate match between candidate and specific role
     */
    private RoleMatch evaluateRoleMatch(Long profileId, RoleProfile roleProfile, 
                                        Set<String> candidateSkills, Integer totalYears, 
                                        String primaryDomain) {
        RoleMatch match = new RoleMatch();
        CandidateProfile profile = new CandidateProfile();
        profile.setId(profileId);
        match.setProfile(profile);
        
        match.setRoleTitle(roleProfile.getTitle());
        match.setRoleDescription(roleProfile.getDescription());
        match.setIndustry(roleProfile.getDomain());
        
        // Calculate skill match percentage
        long matchedSkills = roleProfile.getRequiredSkills().stream()
            .filter(skill -> candidateSkills.contains(skill.toLowerCase().replaceAll("\\s+", "")))
            .count();
        
        double skillMatchPercent = (matchedSkills * 100.0) / roleProfile.getRequiredSkills().size();
        
        // Calculate experience match
        String yearRange = roleProfile.getYearsRequired().replaceAll("[^\\d]", "");
        int minYears = Integer.parseInt(yearRange.isEmpty() ? "0" : yearRange.substring(0, 1));
        double experienceMatchPercent = totalYears >= minYears ? 100 : (totalYears * 100.0) / (minYears + 1);
        
        // Domain alignment
        double domainBonus = primaryDomain.toLowerCase().contains(roleProfile.getDomain().toLowerCase()) ? 15 : 0;
        
        // Overall match
        double overallMatch = (skillMatchPercent * 0.5) + (experienceMatchPercent * 0.35) + (domainBonus * 0.15);
        overallMatch = Math.min(100, overallMatch);
        
        match.setMatchPercentage(overallMatch);
        
        // Determine bucket
        if (overallMatch >= 80) {
            match.setBucket("SWEET_SPOT");
        } else if (overallMatch >= 60) {
            match.setBucket("ADJACENT");
        } else if (overallMatch >= 40) {
            match.setBucket("POSSIBLE");
        } else {
            match.setBucket("AVOID");
        }
        
        // Salary expectation
        match.setExpectedSalaryMin(parseMinSalary(roleProfile.getSalaryRange()));
        match.setExpectedSalaryMax(parseMaxSalary(roleProfile.getSalaryRange()));
        match.setSalaryCurrency("INR");
        
        // Generate reasoning
        StringBuilder reasoning = new StringBuilder();
        reasoning.append("Match based on: ");
        reasoning.append(String.format("Skills (%.0f%%), ", skillMatchPercent));
        reasoning.append(String.format("Experience (%.0f%%) ", experienceMatchPercent));
        reasoning.append(String.format("and Domain (%.0f%%)", domainBonus > 0 ? 100 : 0));
        match.setMatchReasoning(reasoning.toString());
        
        // Skill gaps
        List<String> gaps = roleProfile.getRequiredSkills().stream()
            .filter(skill -> !candidateSkills.contains(skill.toLowerCase().replaceAll("\\s+", "")))
            .collect(Collectors.toList());
        match.setSkillGaps(String.join(", ", gaps));
        
        return match;
    }
    
    /**
     * Calculate total years of experience
     */
    private Integer calculateTotalExperience(List<Experience> experiences) {
        return experiences.stream()
            .mapToInt(e -> e.getDurationMonths() != null ? e.getDurationMonths() : 0)
            .sum() / 12;
    }
    
    /**
     * Extract primary domain from job titles
     */
    private String extractPrimaryDomain(List<Experience> experiences) {
        Map<String, Integer> domains = new HashMap<>();
        
        for (Experience exp : experiences) {
            if (exp.getJobTitle() != null) {
                if (exp.getJobTitle().toLowerCase().contains("marketing")) domains.merge("Marketing", 1, Integer::sum);
                if (exp.getJobTitle().toLowerCase().contains("btl")) domains.merge("BTL", 1, Integer::sum);
                if (exp.getJobTitle().toLowerCase().contains("operations")) domains.merge("Operations", 1, Integer::sum);
                if (exp.getJobTitle().toLowerCase().contains("client")) domains.merge("Client Services", 1, Integer::sum);
            }
        }
        
        return domains.entrySet().stream()
            .max(Comparator.comparingInt(Map.Entry::getValue))
            .map(Map.Entry::getKey)
            .orElse("General");
    }
    
    private Integer parseMinSalary(String range) {
        // Parse "₹25-35 LPA" -> 25
        String[] parts = range.replaceAll("[^\\d-]", "").split("-");
        return Integer.parseInt(parts[0]);
    }
    
    private Integer parseMaxSalary(String range) {
        // Parse "₹25-35 LPA" -> 35
        String[] parts = range.replaceAll("[^\\d-]", "").split("-");
        return Integer.parseInt(parts[parts.length - 1]);
    }
}

/**
 * Internal DTO for role profile
 */
class RoleProfile {
    private String title;
    private String description;
    private String domain;
    private List<String> requiredSkills;
    private String yearsRequired;
    private String salaryRange;
    
    public RoleProfile(String title, String domain, List<String> requiredSkills, String yearsRequired, String salaryRange) {
        this.title = title;
        this.domain = domain;
        this.requiredSkills = requiredSkills;
        this.yearsRequired = yearsRequired;
        this.salaryRange = salaryRange;
    }
    
    public String getTitle() { return title; }
    public String getDescription() { return ""; }
    public String getDomain() { return domain; }
    public List<String> getRequiredSkills() { return requiredSkills; }
    public String getYearsRequired() { return yearsRequired; }
    public String getSalaryRange() { return salaryRange; }
}
