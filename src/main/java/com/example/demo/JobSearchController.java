package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/jobs")
@CrossOrigin(origins = "*")
public class JobSearchController {

    @Autowired
    private JobSearchService jobSearchService;

    @Autowired
    private RoleRecommendationService roleRecommendationService;

    /**
     * Advanced job search with multi-filter support
     */
    @PostMapping("/advanced-search")
    public ResponseEntity<?> advancedJobSearch(@RequestBody SearchFiltersRequest filters) {
        try {
            // Validate filters
            if (filters.getRoles() == null || filters.getRoles().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("At least one role must be selected"));
            }

            // Perform search
            AdvancedSearchResponse searchResponse = jobSearchService.searchWithFilters(filters);

            return ResponseEntity.ok(searchResponse);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Search failed: " + e.getMessage()));
        }
    }

    /**
     * Get job details with full insights
     */
    @GetMapping("/{jobId}/details")
    public ResponseEntity<?> getJobDetails(@PathVariable Long jobId) {
        try {
            JobDetail detail = jobSearchService.getJobDetailWithInsights(jobId);

            return ResponseEntity.ok(detail);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Failed to fetch job details: " + e.getMessage()));
        }
    }

    /**
     * Generate tailored CV for job
     */
    @PostMapping("/{jobId}/generate-tailored-cv")
    public ResponseEntity<?> generateTailoredCV(@PathVariable Long jobId, @RequestBody TailorCVRequest request) {
        try {
            TailoredCVResponse response = jobSearchService.generateTailoredCV(jobId, request.getProfileId());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Failed to generate tailored CV: " + e.getMessage()));
        }
    }

    /**
     * Get ATS score for job
     */
    @PostMapping("/{jobId}/ats-score")
    public ResponseEntity<?> CalculateATSScore(@PathVariable Long jobId, @RequestBody ATSScoreRequest request) {
        try {
            ATSScoreResponse response = jobSearchService.calculateATSScore(jobId, request.getCvContent(), request.getJobDescription());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Failed to calculate ATS score: " + e.getMessage()));
        }
    }

    /**
     * Get organization insights (Glassdoor, AmbitionBox)
     */
    @GetMapping("/organization/{companyName}/insights")
    public ResponseEntity<?> getOrganizationInsights(@PathVariable String companyName) {
        try {
            OrganizationInsight insights = jobSearchService.getOrganizationInsights(companyName);

            return ResponseEntity.ok(insights);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Failed to fetch organization insights: " + e.getMessage()));
        }
    }

    /**
     * Get skill gap analysis with course recommendations
     */
    @PostMapping("/{jobId}/skill-gaps")
    public ResponseEntity<?> getSkillGaps(@PathVariable Long jobId, @RequestBody SkillGapRequest request) {
        try {
            SkillGapResponse response = jobSearchService.analyzeSkillGaps(jobId, request.getUserSkills());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Failed to analyze skill gaps: " + e.getMessage()));
        }
    }

    /**
     * Get success probability for job application
     */
    @PostMapping("/{jobId}/success-probability")
    public ResponseEntity<?> getSuccessProbability(@PathVariable Long jobId, @RequestBody SuccessProbabilityRequest request) {
        try {
            SuccessProbabilityResponse response = jobSearchService.calculateSuccessProbability(
                    jobId,
                    request.getProfileId(),
                    request.getMatchScore()
            );

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Failed to calculate success probability: " + e.getMessage()));
        }
    }

    /**
     * Save job for later
     */
    @PostMapping("/{jobId}/save")
    public ResponseEntity<?> saveJob(@PathVariable Long jobId, @RequestBody SaveJobRequest request) {
        try {
            jobSearchService.saveJob(jobId, request.getProfileId());

            return ResponseEntity.ok(new SuccessResponse("Job saved successfully"));

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Failed to save job: " + e.getMessage()));
        }
    }

    /**
     * Mark job as applied
     */
    @PostMapping("/{jobId}/apply")
    public ResponseEntity<?> applyJob(@PathVariable Long jobId, @RequestBody ApplyJobRequest request) {
        try {
            jobSearchService.applyJob(jobId, request.getProfileId(), request.getTailoredCvId());

            return ResponseEntity.ok(new SuccessResponse("Job application recorded successfully"));

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Failed to apply for job: " + e.getMessage()));
        }
    }

    /**
     * Get user's application history
     */
    @GetMapping("/profile/{profileId}/applications")
    public ResponseEntity<?> getApplicationHistory(@PathVariable Long profileId) {
        try {
            List<ApplicationRecord> applications = jobSearchService.getApplicationHistory(profileId);

            return ResponseEntity.ok(new HashMap<String, Object>() {{
                put("applications", applications);
                put("total", applications.size());
            }});

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Failed to fetch application history: " + e.getMessage()));
        }
    }

    // Inner classes
    public static class SearchFiltersRequest {
        private List<String> roles;
        private List<Map<String, String>> locations;
        private List<String> companies;
        private Map<String, Integer> salaryRange;
        private List<String> experienceLevel;
        private List<String> jobType;
        private String sortBy;

        // Getters and setters
        public List<String> getRoles() { return roles; }
        public void setRoles(List<String> roles) { this.roles = roles; }

        public List<Map<String, String>> getLocations() { return locations; }
        public void setLocations(List<Map<String, String>> locations) { this.locations = locations; }

        public List<String> getCompanies() { return companies; }
        public void setCompanies(List<String> companies) { this.companies = companies; }

        public Map<String, Integer> getSalaryRange() { return salaryRange; }
        public void setSalaryRange(Map<String, Integer> salaryRange) { this.salaryRange = salaryRange; }

        public List<String> getExperienceLevel() { return experienceLevel; }
        public void setExperienceLevel(List<String> experienceLevel) { this.experienceLevel = experienceLevel; }

        public List<String> getJobType() { return jobType; }
        public void setJobType(List<String> jobType) { this.jobType = jobType; }

        public String getSortBy() { return sortBy; }
        public void setSortBy(String sortBy) { this.sortBy = sortBy; }
    }

    public static class AdvancedSearchResponse {
        public List<JobListing> jobs;
        public int totalCount;
        public Map<String, Integer> filterStats;

        public AdvancedSearchResponse(List<JobListing> jobs, int totalCount, Map<String, Integer> filterStats) {
            this.jobs = jobs;
            this.totalCount = totalCount;
            this.filterStats = filterStats;
        }
    }

    public static class JobListing {
        public Long id;
        public String title;
        public String company;
        public String location;
        public Map<String, Integer> salary;
        public int matchPercentage;
        public int postedDaysAgo;
        public String description;
        public String status;
        public double glassdoorRating;
        public double ambitionboxRating;
    }

    public static class JobDetail {
        public Long id;
        public String title;
        public String company;
        public String fullDescription;
        public int atsScore;
        public int successProbability;
        public OrganizationInsight companyInsight;
        public SkillGapResponse skillGaps;
        public Map<String, Integer> salary;
        public List<String> requiredSkills;
    }

    public static class TailorCVRequest {
        public Long profileId;
        public Long jobId;

        public Long getProfileId() { return profileId; }
        public void setProfileId(Long profileId) { this.profileId = profileId; }

        public Long getJobId() { return jobId; }
        public void setJobId(Long jobId) { this.jobId = jobId; }
    }

    public static class TailoredCVResponse {
        public Long cvId;
        public String content;
        public List<String> highlightedKeywords;
        public int matchScore;

        public TailoredCVResponse(Long cvId, String content, List<String> keywords, int score) {
            this.cvId = cvId;
            this.content = content;
            this.highlightedKeywords = keywords;
            this.matchScore = score;
        }
    }

    public static class ATSScoreRequest {
        public String cvContent;
        public String jobDescription;

        public String getCvContent() { return cvContent; }
        public void setCvContent(String cvContent) { this.cvContent = cvContent; }

        public String getJobDescription() { return jobDescription; }
        public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }
    }

    public static class ATSScoreResponse {
        public int score;
        public String guarantee;
        public List<String> matchedKeywords;
        public List<String> missingKeywords;

        public ATSScoreResponse(int score, String guarantee, List<String> matched, List<String> missing) {
            this.score = score;
            this.guarantee = guarantee;
            this.matchedKeywords = matched;
            this.missingKeywords = missing;
        }
    }

    public static class OrganizationInsight {
        public String companyName;
        public double glassdoorRating;
        public double ambitionboxRating;
        public String cultureSummary;
        public List<String> pros;
        public List<String> cons;
        public List<String> redFlags;
        public Map<String, String> salaryByRole;
    }

    public static class SkillGapRequest {
        public List<String> userSkills;

        public List<String> getUserSkills() { return userSkills; }
        public void setUserSkills(List<String> userSkills) { this.userSkills = userSkills; }
    }

    public static class SkillGapResponse {
        public List<String> missingSkills;
        public List<CourseRecommendation> freeCourses;
        public List<CourseRecommendation> paidCourses;

        public SkillGapResponse(List<String> missing, List<CourseRecommendation> free, List<CourseRecommendation> paid) {
            this.missingSkills = missing;
            this.freeCourses = free;
            this.paidCourses = paid;
        }
    }

    public static class CourseRecommendation {
        public String name;
        public String platform;
        public String explanation;
        public int hours;
        public boolean isFree;
        public int price;

        public CourseRecommendation(String name, String platform, String explanation, int hours, boolean isFree, int price) {
            this.name = name;
            this.platform = platform;
            this.explanation = explanation;
            this.hours = hours;
            this.isFree = isFree;
            this.price = price;
        }
    }

    public static class SuccessProbabilityRequest {
        public Long profileId;
        public int matchScore;

        public Long getProfileId() { return profileId; }
        public void setProfileId(Long profileId) { this.profileId = profileId; }

        public int getMatchScore() { return matchScore; }
        public void setMatchScore(int matchScore) { this.matchScore = matchScore; }
    }

    public static class SuccessProbabilityResponse {
        public int probability;
        public String explanation;
        public List<String> positiveFactors;
        public List<String> riskFactors;

        public SuccessProbabilityResponse(int prob, String exp, List<String> positive, List<String> risk) {
            this.probability = prob;
            this.explanation = exp;
            this.positiveFactors = positive;
            this.riskFactors = risk;
        }
    }

    public static class SaveJobRequest {
        public Long profileId;

        public Long getProfileId() { return profileId; }
        public void setProfileId(Long profileId) { this.profileId = profileId; }
    }

    public static class ApplyJobRequest {
        public Long profileId;
        public Long tailoredCvId;

        public Long getProfileId() { return profileId; }
        public void setProfileId(Long profileId) { this.profileId = profileId; }

        public Long getTailoredCvId() { return tailoredCvId; }
        public void setTailoredCvId(Long tailoredCvId) { this.tailoredCvId = tailoredCvId; }
    }

    public static class ApplicationRecord {
        public Long jobId;
        public String jobTitle;
        public String company;
        public String applicationDate;
        public String status;
        public int matchScore;

        public ApplicationRecord(Long jobId, String title, String company, String date, String status, int score) {
            this.jobId = jobId;
            this.jobTitle = title;
            this.company = company;
            this.applicationDate = date;
            this.status = status;
            this.matchScore = score;
        }
    }

    public static class ErrorResponse {
        public String error;

        public ErrorResponse(String error) {
            this.error = error;
        }
    }

    public static class SuccessResponse {
        public String message;

        public SuccessResponse(String message) {
            this.message = message;
        }
    }
}
