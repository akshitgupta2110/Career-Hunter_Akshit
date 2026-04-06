package com.example.demo;

import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class RoleRecommendationService {

    /**
     * Generate personalized role recommendations based on CV analysis
     */
    public IntelligentCVAnalysisService.RoleRecommendations generatePersonalizedRecommendations(
            IntelligentCVAnalysisService.ExperienceAnalysis experience,
            String baseCvSummary) {

        List<IntelligentCVAnalysisService.RoleCard> sweetSpotRoles = new ArrayList<>();
        List<IntelligentCVAnalysisService.RoleCard> adjacentRoles = new ArrayList<>();
        List<String> rolesAvoid = new ArrayList<>();

        // Analyze experience to determine expertise areas
        Set<String> skills = experience.getSkills();
        int yearsOfExperience = experience.getTotalYears();

        // Generate sweet-spot roles (80%+ match)
        if (hasBTLExpertise(skills) && yearsOfExperience >= 10) {
            sweetSpotRoles.add(new IntelligentCVAnalysisService.RoleCard(
                    "Deputy General Manager - BTL",
                    "Lead BTL and events strategy for organization. Manage vendor relationships, event planning, and brand activations across regions.",
                    85,
                    Arrays.asList("Publicis", "WPP", "Shobiz", "Laqshya", "Percept"),
                    new IntelligentCVAnalysisService.SalaryRange(18, 28, "LPA"),
                    Arrays.asList("BTL Strategy", "Team Management", "Vendor Management")
            ));

            sweetSpotRoles.add(new IntelligentCVAnalysisService.RoleCard(
                    "Associate Vice President - Marketing Operations",
                    "Strategic role managing marketing operations, field teams, and vendor ecosystem. Focus on process excellence and scalability.",
                    83,
                    Arrays.asList("Swiggy", "Zepto", "Blinkit", "Big Basket"),
                    new IntelligentCVAnalysisService.SalaryRange(20, 32, "LPA"),
                    Arrays.asList("Marketing Ops", "Process Management", "Strategic Planning")
            ));

            sweetSpotRoles.add(new IntelligentCVAnalysisService.RoleCard(
                    "Senior Manager - BTL & Brand Activations",
                    "Execute large-scale BTL campaigns, manage agency partnerships, and deliver on-ground activations.",
                    82,
                    Arrays.asList("Urban Company", "MyGate", "Zomato", "Flipkart"),
                    new IntelligentCVAnalysisService.SalaryRange(16, 25, "LPA"),
                    Arrays.asList("Campaign Management", "BTL Execution", "Agency Relations")
            ));
        }

        // Generate adjacent roles (60-79% match)
        if (hasMarketingBackground(skills)) {
            adjacentRoles.add(new IntelligentCVAnalysisService.RoleCard(
                    "Regional Marketing Manager",
                    "Drive regional marketing strategy, manage local campaigns, build distributor relationships. Ideal for quick commerce and D2C brands.",
                    75,
                    Arrays.asList("Swiggy", "Zepto", "Blinkit", "D2C Brands"),
                    new IntelligentCVAnalysisService.SalaryRange(14, 22, "LPA"),
                    Arrays.asList("Regional Strategy", "Budget Management", "Analytics")
            ));

            adjacentRoles.add(new IntelligentCVAnalysisService.RoleCard(
                    "Head of Field Marketing",
                    "Oversee field teams, manage on-ground activations, coordinate with regional managers across zones.",
                    72,
                    Arrays.asList("Mondelez", "PepsiCo", "ITC", "GSK"),
                    new IntelligentCVAnalysisService.SalaryRange(15, 26, "LPA"),
                    Arrays.asList("Field Operations", "Team Leadership", "Distribution")
            ));

            adjacentRoles.add(new IntelligentCVAnalysisService.RoleCard(
                    "AVP - Client Servicing (Agency-side)",
                    "Manage key client accounts, coordinate campaigns, ensure delivery excellence. Agencies: Shobiz, Percept, Laqshya, Dentsu X, Geometry.",
                    68,
                    Arrays.asList("Shobiz", "Percept", "Laqshya", "Dentsu X", "Geometry"),
                    new IntelligentCVAnalysisService.SalaryRange(13, 21, "LPA"),
                    Arrays.asList("Client Management", "Project Management", "Strategic Communication")
            ));
        }

        // Roles to avoid (based on experience gaps)
        rolesAvoid.add("Pure Digital Marketing Manager - You don't have depth in digital channels (PPC, SEO, social)");
        rolesAvoid.add("Performance Marketing Specialist - Analytics-heavy role requiring strong SQL/Python, beyond your background");
        rolesAvoid.add("Brand Manager - CPG brand management requires different skill set and background");
        rolesAvoid.add("Procurement Manager - Vendor ops experience ≠ procurement expertise");
        rolesAvoid.add("Sales Manager - Your strength is B2B marketing operations, not B2B sales closing");

        return new IntelligentCVAnalysisService.RoleRecommendations(
                sweetSpotRoles,
                adjacentRoles,
                rolesAvoid
        );
    }

    /**
     * Check if experience has BTL expertise
     */
    private boolean hasBTLExpertise(Set<String> skills) {
        for (String skill : skills) {
            String lower = skill.toLowerCase();
            if (lower.contains("btl") || lower.contains("event") || lower.contains("activation") ||
                    lower.contains("brand activation") || lower.contains("ground")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Check if has general marketing background
     */
    private boolean hasMarketingBackground(Set<String> skills) {
        for (String skill : skills) {
            String lower = skill.toLowerCase();
            if (lower.contains("marketing") || lower.contains("campaign") || lower.contains("brand")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Legacy method: Get hardcoded roles (kept for backward compatibility)
     */
    public List<RoleProfile> getRoleProfiles() {
        List<RoleProfile> roles = new ArrayList<>();

        roles.add(new RoleProfile(
                1, "Senior Manager BTL", 83, "Lead BTL and brand activation campaigns across regions"
        ));
        roles.add(new RoleProfile(
                2, "Deputy General Manager", 80, "Strategic marketing operations and vendor management"
        ));
        roles.add(new RoleProfile(
                3, "Associate Vice President", 78, "Senior marketing strategy and team leadership"
        ));
        roles.add(new RoleProfile(
                4, "Regional Marketing Manager", 75, "Regional campaigns and distributor management"
        ));
        roles.add(new RoleProfile(
                5, "Head of Field Marketing", 72, "Oversee field teams and on-ground activations"
        ));
        roles.add(new RoleProfile(
                6, "AVP Client Servicing", 68, "Agency-side client management and campaign coordination"
        ));
        roles.add(new RoleProfile(
                7, "Marketing Operations Manager", 70, "Optimize marketing processes and workflows"
        ));

        return roles;
    }

    /**
     * Score a job against user profile
     */
    public JobMatchScore scoreJobMatch(JobPosting job, IntelligentCVAnalysisService.ExperienceAnalysis experience) {
        int skillMatch = calculateSkillMatch(job.getRequiredSkills(), experience.getSkills());
        int experienceMatch = calculateExperienceMatch(job.getYearsRequired(), experience.getTotalYears());
        int industryMatch = calculateIndustryMatch(job.getIndustryPreference(), experience.getSkills());

        int totalScore = (skillMatch * 50) / 100 + (experienceMatch * 35) / 100 + (industryMatch * 15) / 100;

        return new JobMatchScore(
                totalScore,
                skillMatch,
                experienceMatch,
                industryMatch,
                generateMatchExplanation(skillMatch, experienceMatch, industryMatch)
        );
    }

    private int calculateSkillMatch(List<String> requiredSkills, Set<String> userSkills) {
        if (requiredSkills.isEmpty()) return 50; // Default if no skills specified

        int matches = 0;
        for (String required : requiredSkills) {
            if (userSkills.stream().anyMatch(s -> s.toLowerCase().contains(required.toLowerCase()))) {
                matches++;
            }
        }

        return (matches * 100) / requiredSkills.size();
    }

    private int calculateExperienceMatch(int yearsRequired, int userYears) {
        if (userYears >= yearsRequired) {
            return 100;
        }
        return (userYears * 100) / Math.max(yearsRequired, 1);
    }

    private int calculateIndustryMatch(String industry, Set<String> userSkills) {
        if (industry == null || industry.isEmpty()) return 50;

        String lower = industry.toLowerCase();
        for (String skill : userSkills) {
            if (skill.toLowerCase().contains(lower) || lower.contains(skill.toLowerCase())) {
                return 90;
            }
        }
        return 50;
    }

    private String generateMatchExplanation(int skillMatch, int experienceMatch, int industryMatch) {
        StringBuilder explanation = new StringBuilder();

        if (skillMatch >= 80) {
            explanation.append("Excellent skill match. ");
        } else if (skillMatch >= 60) {
            explanation.append("Good skill match with some gaps. ");
        } else {
            explanation.append("Some skill gaps that need upskilling. ");
        }

        if (experienceMatch >= 100) {
            explanation.append("You have sufficient experience. ");
        } else if (experienceMatch >= 70) {
            explanation.append("You're slightly below ideal experience level. ");
        } else {
            explanation.append("You need more experience for this role. ");
        }

        return explanation.toString();
    }

    // Inner classes
    public static class RoleProfile {
        public int id;
        public String name;
        public int matchPercentage;
        public String description;

        public RoleProfile(int id, String name, int matchPercentage, String description) {
            this.id = id;
            this.name = name;
            this.matchPercentage = matchPercentage;
            this.description = description;
        }
    }

    public static class JobMatchScore {
        public int totalScore;
        public int skillScore;
        public int experienceScore;
        public int industryScore;
        public String explanation;

        public JobMatchScore(int totalScore, int skillScore, int experienceScore, int industryScore, String explanation) {
            this.totalScore = totalScore;
            this.skillScore = skillScore;
            this.experienceScore = experienceScore;
            this.industryScore = industryScore;
            this.explanation = explanation;
        }
    }

    public static class JobPosting {
        private String title;
        private List<String> requiredSkills;
        private int yearsRequired;
        private String industryPreference;

        public JobPosting(String title, List<String> requiredSkills, int yearsRequired, String industryPreference) {
            this.title = title;
            this.requiredSkills = requiredSkills;
            this.yearsRequired = yearsRequired;
            this.industryPreference = industryPreference;
        }

        public String getTitle() { return title; }
        public List<String> getRequiredSkills() { return requiredSkills; }
        public int getYearsRequired() { return yearsRequired; }
        public String getIndustryPreference() { return industryPreference; }
    }
}
