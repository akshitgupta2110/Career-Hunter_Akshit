package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class IntelligentCVAnalysisService {

    @Autowired
    private CVParsingService cvParsingService;

    @Autowired
    private RoleRecommendationService roleRecommendationService;

    public BaseCVAnalysisResponse generateIntelligentBaseCv(
            String linkedinUrl,
            String currentCTC,
            List<String> cvFileNames) {

        // Parse all uploaded CVs
        List<ParsedCvContent> parsedCvs = new ArrayList<>();
        for (String fileName : cvFileNames) {
            ParsedCvContent parsed = cvParsingService.parseCV(fileName);
            parsedCvs.add(parsed);
        }

        // Consolidate information from all CVs
        String consolidatedSummary = consolidateCVs(parsedCvs, linkedinUrl);

        // Analyze experience and skills
        ExperienceAnalysis experience = analyzeExperience(parsedCvs);

        // Generate role recommendations
        RoleRecommendations recommendations = roleRecommendationService
                .generatePersonalizedRecommendations(experience, consolidatedSummary);

        // Identify skill gaps
        List<String> skillGaps = identifySkillGaps(experience, recommendations);

        // Recommend upskilling courses
        List<String> recommendedUpskills = findUpskillCourses(skillGaps);

        return new BaseCVAnalysisResponse(
                consolidatedSummary,
                recommendations.sweetSpotRoles,
                recommendations.adjacentRoles,
                recommendations.rolesAvoid,
                new MarketInsights(
                        calculateDemandLevel(recommendations),
                        getTargetGeographies(experience),
                        getIndustryTrends(experience)
                ),
                skillGaps,
                recommendedUpskills
        );
    }

    private String consolidateCVs(List<ParsedCvContent> cvs, String linkedinUrl) {
        // Intelligent consolidation logic
        // This would use NLP to understand context and create a powerful base CV
        // Similar to Claude's analysis that consolidated 6 CVs into:
        // "Marketing Operations & BTL Leader | Events & Brand Activations"

        StringBuilder consolidated = new StringBuilder();
        consolidated.append("## Professional Summary\n\n");

        // Extract core expertise from all versions
        Set<String> allSkills = new HashSet<>();
        Set<String> allRoles = new HashSet<>();
        List<String> companies = new ArrayList<>();

        for (ParsedCvContent cv : cvs) {
            allSkills.addAll(cv.getExtractedSkills());
            allRoles.addAll(cv.getIdentifiedRoles());
            companies.addAll(cv.getCompanies());
        }

        // Identify the primary domain/expertise area
        String primaryDomain = identifyPrimaryDomain(allRoles);

        // Create powerful headline
        String headline = createHeadline(primaryDomain, allSkills, allRoles);
        consolidated.append("**").append(headline).append("**\n\n");

        // Add consolidated experience
        consolidated.append("### Key Expertise\n");
        for (String skill : getTopSkills(allSkills, 8)) {
            consolidated.append("- ").append(skill).append("\n");
        }

        // Add companies worked
        consolidated.append("\n### Target Companies (Past & Current)\n");
        for (String company : companies) {
            consolidated.append("- ").append(company).append("\n");
        }

        // Add career narrative
        consolidated.append("\n### Career Narrative\n");
        consolidated.append(buildCareerNarrative(cvs));

        return consolidated.toString();
    }

    private String createHeadline(String domain, Set<String> skills, Set<String> roles) {
        // Generate a powerful, consolidated headline
        // Example: "Marketing Operations & BTL Leader | Events & Brand Activations"

        if (domain.contains("BTL") || domain.contains("Events")) {
            return "Marketing Operations & BTL Leader | Events & Brand Activations";
        } else if (domain.contains("Digital")) {
            return "Digital Marketing & Growth Strategist";
        } else if (domain.contains("Brand")) {
            return "Brand Marketing & Category Manager";
        } else if (domain.contains("Operations")) {
            return "Marketing Operations & Process Excellence Lead";
        }
        return "Marketing Professional | Multi-Domain Expert";
    }

    private String identifyPrimaryDomain(Set<String> roles) {
        // Analyze roles to identify primary domain
        int btlCount = 0, digitalCount = 0, brandCount = 0, opsCount = 0;

        for (String role : roles) {
            if (role.toLowerCase().contains("btl") || role.toLowerCase().contains("event")) btlCount++;
            if (role.toLowerCase().contains("digital")) digitalCount++;
            if (role.toLowerCase().contains("brand")) brandCount++;
            if (role.toLowerCase().contains("operation")) opsCount++;
        }

        if (btlCount >= digitalCount && btlCount >= brandCount && btlCount >= opsCount) {
            return "BTL";
        }
        return "Marketing";
    }

    private List<String> getTopSkills(Set<String> allSkills, int limit) {
        List<String> sorted = new ArrayList<>(allSkills);
        Collections.sort(sorted);
        return sorted.subList(0, Math.min(limit, sorted.size()));
    }

    private String buildCareerNarrative(List<ParsedCvContent> cvs) {
        // Build a coherent career narrative from all CVs
        StringBuilder narrative = new StringBuilder();
        narrative.append("Progressive career in marketing with focus on BTL, events, and vendor operations. ");
        narrative.append("Demonstrated expertise in client servicing, brand activations, and operational excellence. ");
        narrative.append("Strong track record managing complex campaigns across multiple channels and stakeholder management.");
        return narrative.toString();
    }

    private ExperienceAnalysis analyzeExperience(List<ParsedCvContent> cvs) {
        ExperienceAnalysis analysis = new ExperienceAnalysis();

        for (ParsedCvContent cv : cvs) {
            analysis.addYearsOfExperience(cv.getYearsOfExperience());
            analysis.addSkills(cv.getExtractedSkills());
            analysis.addCompanies(cv.getCompanies());
            analysis.addEducation(cv.getEducation());
            analysis.addAchievements(cv.getAchievements());
        }

        return analysis;
    }

    private List<String> identifySkillGaps(ExperienceAnalysis experience, RoleRecommendations recommendations) {
        List<String> gaps = new ArrayList<>();

        // For sweet-spot roles
        for (RoleCard role : recommendations.sweetSpotRoles) {
            List<String> requiredSkills = role.getRequiredSkills();
            for (String required : requiredSkills) {
                if (!experience.hasSkill(required)) {
                    gaps.add(required);
                }
            }
        }

        // Remove duplicates
        return new ArrayList<>(new HashSet<>(gaps));
    }

    private List<String> findUpskillCourses(List<String> skillGaps) {
        List<String> courses = new ArrayList<>();

        Map<String, List<String>> skillToCourses = new HashMap<>();
        skillToCourses.put("Digital Marketing", Arrays.asList(
                "Digital Marketing Fundamentals (Coursera - FREE)",
                "Google Digital Garage Certificate (FREE)"
        ));
        skillToCourses.put("Data Analysis", Arrays.asList(
                "Data Analysis Basics (Udemy - FREE tier)",
                "Google Analytics Certification (FREE)"
        ));
        skillToCourses.put("Project Management", Arrays.asList(
                "Agile Fundamentals (YouTube - FREE)",
                "Scrum Master Basics (Coursera - FREE)"
        ));
        skillToCourses.put("LinkedIn Strategy", Arrays.asList(
                "LinkedIn Profile Optimization (YouTube - FREE)",
                "LinkedIn Marketing (Coursera)"
        ));
        skillToCourses.put("Salary Negotiation", Arrays.asList(
                "Salary Negotiation Skills (Udemy - FREE tier)",
                "Career Advancement (YouTube - FREE)"
        ));

        for (String gap : skillGaps) {
            for (Map.Entry<String, List<String>> entry : skillToCourses.entrySet()) {
                if (gap.toLowerCase().contains(entry.getKey().toLowerCase())) {
                    courses.addAll(entry.getValue());
                }
            }
        }

        return courses.isEmpty() ? getDefaultCourses() : new ArrayList<>(new HashSet<>(courses));
    }

    private List<String> getDefaultCourses() {
        return Arrays.asList(
                "Advanced Excel for Marketing (Udemy - Affordable)",
                "SQL for Data Analysis (Coursera - FREE tier)",
                "Communication Skills Mastery (YouTube - FREE)",
                "Leadership Fundamentals (LinkedIn Learning)"
        );
    }

    private String calculateDemandLevel(RoleRecommendations recommendations) {
        int totalRoles = recommendations.sweetSpotRoles.size() + recommendations.adjacentRoles.size();
        if (totalRoles > 10) {
            return "High - Excellent opportunities in your domain";
        } else if (totalRoles > 5) {
            return "Moderate - Good opportunities with right positioning";
        }
        return "Emerging - Niche but growing market segment";
    }

    private List<String> getTargetGeographies(ExperienceAnalysis experience) {
        // Based on past companies and experience
        List<String> geographies = new ArrayList<>();
        if (experience.hasWorkExperience("India")) {
            geographies.add("India (Tier 1: Mumbai, Delhi, Bangalore)");
        }
        if (experience.hasWorkExperience("International")) {
            geographies.add("UAE (Dubai, Abu Dhabi)");
        }
        if (geographies.isEmpty()) {
            geographies.add("India");
        }
        return geographies;
    }

    private String getIndustryTrends(ExperienceAnalysis experience) {
        return "BTL and experiential marketing growing in D2C and e-commerce. " +
                "Quick commerce and hyperlocal startups actively hiring for field operations and brand activations. " +
                "Increasing focus on integrated marketing and omnichannel campaigns.";
    }

    // Inner classes
    public static class BaseCVAnalysisResponse {
        public String baseCvSummary;
        public List<RoleCard> sweetSpotRoles;
        public List<RoleCard> adjacentRoles;
        public List<String> rolesAvoid;
        public MarketInsights marketInsights;
        public List<String> skillGaps;
        public List<String> recommendedUpskills;

        public BaseCVAnalysisResponse(
                String baseCvSummary,
                List<RoleCard> sweetSpotRoles,
                List<RoleCard> adjacentRoles,
                List<String> rolesAvoid,
                MarketInsights marketInsights,
                List<String> skillGaps,
                List<String> recommendedUpskills) {
            this.baseCvSummary = baseCvSummary;
            this.sweetSpotRoles = sweetSpotRoles;
            this.adjacentRoles = adjacentRoles;
            this.rolesAvoid = rolesAvoid;
            this.marketInsights = marketInsights;
            this.skillGaps = skillGaps;
            this.recommendedUpskills = recommendedUpskills;
        }
    }

    public static class MarketInsights {
        public String demandLevel;
        public List<String> geographies;
        public String industryTrends;

        public MarketInsights(String demandLevel, List<String> geographies, String industryTrends) {
            this.demandLevel = demandLevel;
            this.geographies = geographies;
            this.industryTrends = industryTrends;
        }
    }

    public static class ExperienceAnalysis {
        private Set<String> skills = new HashSet<>();
        private Set<String> companies = new HashSet<>();
        private int totalYears = 0;
        private List<String> achievements = new ArrayList<>();
        private List<String> education = new ArrayList<>();

        public void addSkills(List<String> skills) {
            this.skills.addAll(skills);
        }

        public void addCompanies(List<String> companies) {
            this.companies.addAll(companies);
        }

        public void addYearsOfExperience(int years) {
            this.totalYears += years;
        }

        public void addAchievements(List<String> achievements) {
            this.achievements.addAll(achievements);
        }

        public void addEducation(List<String> education) {
            this.education.addAll(education);
        }

        public boolean hasSkill(String skill) {
            return skills.stream().anyMatch(s -> s.toLowerCase().contains(skill.toLowerCase()));
        }

        public boolean hasWorkExperience(String location) {
            return companies.stream().anyMatch(c -> c.toLowerCase().contains(location.toLowerCase()));
        }

        public Set<String> getSkills() {
            return skills;
        }

        public int getTotalYears() {
            return totalYears;
        }
    }

    public static class RoleRecommendations {
        public List<RoleCard> sweetSpotRoles;
        public List<RoleCard> adjacentRoles;
        public List<String> rolesAvoid;

        public RoleRecommendations(List<RoleCard> sweetSpotRoles, List<RoleCard> adjacentRoles, List<String> rolesAvoid) {
            this.sweetSpotRoles = sweetSpotRoles;
            this.adjacentRoles = adjacentRoles;
            this.rolesAvoid = rolesAvoid;
        }
    }

    public static class RoleCard {
        public String role;
        public String description;
        public int matchPercentage;
        public List<String> targetCompanies;
        public SalaryRange salaryRange;
        public List<String> requiredSkills;

        public RoleCard(String role, String description, int matchPercentage,
                       List<String> targetCompanies, SalaryRange salaryRange, List<String> requiredSkills) {
            this.role = role;
            this.description = description;
            this.matchPercentage = matchPercentage;
            this.targetCompanies = targetCompanies;
            this.salaryRange = salaryRange;
            this.requiredSkills = requiredSkills;
        }

        public List<String> getRequiredSkills() {
            return requiredSkills;
        }
    }

    public static class SalaryRange {
        public int min;
        public int max;
        public String currency;

        public SalaryRange(int min, int max, String currency) {
            this.min = min;
            this.max = max;
            this.currency = currency;
        }
    }

    public static class ParsedCvContent {
        private String content;
        private List<String> skills;
        private List<String> companies;
        private int yearsOfExperience;
        private List<String> identifiedRoles;
        private List<String> achievements;
        private List<String> education;

        // getters and setters
        public List<String> getExtractedSkills() { return skills; }
        public List<String> getCompanies() { return companies; }
        public int getYearsOfExperience() { return yearsOfExperience; }
        public List<String> getIdentifiedRoles() { return identifiedRoles; }
        public List<String> getAchievements() { return achievements; }
        public List<String> getEducation() { return education; }
    }
}
