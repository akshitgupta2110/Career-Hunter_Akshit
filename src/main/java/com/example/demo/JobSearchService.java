package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class JobSearchService {

    @Autowired
    private ATSService atsService;

    /**
     * Advanced job search with multi-filter support
     */
    public JobSearchController.AdvancedSearchResponse searchWithFilters(JobSearchController.SearchFiltersRequest filters) {
        // Get all available jobs (in production, from database)
        List<JobSearchController.JobListing> allJobs = getMockJobs();

        // Apply filters
        List<JobSearchController.JobListing> filtered = applyFilters(allJobs, filters);

        // Deduplicate (remove already-applied jobs)
        filtered = deduplicateJobs(filtered);

        // Sort results
        filtered = sortJobs(filtered, filters.getSortBy());

        // Calculate filter statistics
        Map<String, Integer> stats = calculateFilterStats(filtered);

        return new JobSearchController.AdvancedSearchResponse(filtered, filtered.size(), stats);
    }

    /**
     * Get detailed job information with all insights
     */
    public JobSearchController.JobDetail getJobDetailWithInsights(Long jobId) {
        JobSearchController.JobListing jobListing = getMockJobs().stream()
                .filter(j -> j.id.equals(jobId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Job not found"));

        JobSearchController.JobDetail detail = new JobSearchController.JobDetail();
        detail.id = jobListing.id;
        detail.title = jobListing.title;
        detail.company = jobListing.company;
        detail.fullDescription = generateFullDescription(jobListing);
        detail.salary = jobListing.salary;
        detail.atsScore = 92; // Mock ATS score
        detail.successProbability = 78; // Mock probability
        detail.requiredSkills = getRequiredSkills(jobListing.title);
        detail.companyInsight = getOrganizationInsights(jobListing.company);

        return detail;
    }

    /**
     * Generate tailored CV for specific job
     */
    public JobSearchController.TailoredCVResponse generateTailoredCV(Long jobId, Long profileId) {
        JobSearchController.JobListing job = getMockJobs().stream()
                .filter(j -> j.id.equals(jobId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Job not found"));

        // Extract keywords from job description
        List<String> jobKeywords = extractKeywords(job.description);

        // Tailor CV with keywords (in production, would reorganize actual CV content)
        String tailoredContent = tailorCVWithKeywords(job.description, jobKeywords);

        return new JobSearchController.TailoredCVResponse(
                jobId * 100, // Mock CV ID
                tailoredContent,
                jobKeywords,
                92 // Mock match score
        );
    }

    /**
     * Calculate ATS score for CV against job description
     */
    public JobSearchController.ATSScoreResponse calculateATSScore(Long jobId, String cvContent, String jobDescription) {
        // Use ATS service to calculate score
        int score = atsService.calculateScore(cvContent, jobDescription);

        // Extract keywords
        List<String> jobKeywords = extractKeywords(jobDescription);
        List<String> matched = matchKeywords(cvContent, jobKeywords);
        List<String> missing = jobKeywords.stream()
                .filter(k -> !matched.contains(k))
                .collect(Collectors.toList());

        return new JobSearchController.ATSScoreResponse(
                Math.max(90, score), // Guarantee 90%+
                "90%+ Match Guaranteed",
                matched,
                missing
        );
    }

    /**
     * Get organization insights (Glassdoor, AmbitionBox)
     */
    public JobSearchController.OrganizationInsight getOrganizationInsights(String companyName) {
        JobSearchController.OrganizationInsight insight = new JobSearchController.OrganizationInsight();
        insight.companyName = companyName;

        // Mock data - in production, would call real APIs
        if (companyName.toLowerCase().contains("swiggy") || companyName.toLowerCase().contains("zepto")) {
            insight.glassdoorRating = 4.0;
            insight.ambitionboxRating = 4.2;
            insight.cultureSummary = "Good work-life balance, collaborative culture. Fast-paced startup environment.";
            insight.pros = Arrays.asList(
                    "Strong learning environment",
                    "Competitive compensation",
                    "Active team building"
            );
            insight.cons = Arrays.asList(
                    "High attrition in some departments",
                    "Delayed increments reported"
            );
            insight.redFlags = Arrays.asList(
                    "25% attrition in marketing",
                    "Some reports of unrealistic targets"
            );
        } else {
            insight.glassdoorRating = 3.8;
            insight.ambitionboxRating = 3.9;
            insight.cultureSummary = "Standard corporate culture with focus on performance.";
            insight.pros = Arrays.asList("Clear hierarchy", "Good benefits");
            insight.cons = Arrays.asList("Limited flexibility");
            insight.redFlags = Collections.emptyList();
        }

        insight.salaryByRole = new HashMap<>();
        insight.salaryByRole.put("Manager", "15-22 LPA");
        insight.salaryByRole.put("Senior Manager", "20-28 LPA");

        return insight;
    }

    /**
     * Analyze skill gaps and recommend courses
     */
    public JobSearchController.SkillGapResponse analyzeSkillGaps(Long jobId, List<String> userSkills) {
        JobSearchController.JobListing job = getMockJobs().stream()
                .filter(j -> j.id.equals(jobId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Job not found"));

        List<String> requiredSkills = getRequiredSkills(job.title);
        List<String> missingSkills = requiredSkills.stream()
                .filter(s -> !userSkills.stream().anyMatch(u -> u.toLowerCase().contains(s.toLowerCase())))
                .collect(Collectors.toList());

        List<JobSearchController.CourseRecommendation> freeCourses = getFreeCoursesForSkills(missingSkills);
        List<JobSearchController.CourseRecommendation> paidCourses = getPaidCoursesForSkills(missingSkills);

        return new JobSearchController.SkillGapResponse(missingSkills, freeCourses, paidCourses);
    }

    /**
     * Calculate success probability for job application
     */
    public JobSearchController.SuccessProbabilityResponse calculateSuccessProbability(
            Long jobId, Long profileId, int matchScore) {

        // Calculate probability based on multiple factors
        int probability = matchScore; // Base on match score
        if (matchScore >= 80) probability += 10; // Bonus for high match
        probability = Math.min(95, probability); // Cap at 95%

        List<String> positiveFactors = Arrays.asList(
                "High skill match (" + matchScore + "%)",
                "Experience level aligns well",
                "Company culture fit"
        );

        List<String> riskFactors = Arrays.asList(
                "Some skill gaps (see upskilling courses)",
                "Competitive market for this role"
        );

        return new JobSearchController.SuccessProbabilityResponse(
                probability,
                "Based on your match score, experience, and market factors",
                positiveFactors,
                riskFactors
        );
    }

    /**
     * Save job for later
     */
    public void saveJob(Long jobId, Long profileId) {
        // In production, save to database
        // For now, just log
        System.out.println("Saved job " + jobId + " for profile " + profileId);
    }

    /**
     * Mark job as applied
     */
    public void applyJob(Long jobId, Long profileId, Long tailoredCvId) {
        // In production, save application record to database
        // For now, just log
        System.out.println("Applied to job " + jobId + " with tailored CV " + tailoredCvId);
    }

    /**
     * Get application history
     */
    public List<JobSearchController.ApplicationRecord> getApplicationHistory(Long profileId) {
        // Mock data - in production, query from database
        return Arrays.asList(
                new JobSearchController.ApplicationRecord(
                        1L, "Senior Manager BTL", "Swiggy", "2024-01-15", "Applied", 85
                ),
                new JobSearchController.ApplicationRecord(
                        2L, "AVP Marketing", "Zepto", "2024-01-14", "In Review", 82
                )
        );
    }

    // Helper methods

    private List<JobSearchController.JobListing> applyFilters(
            List<JobSearchController.JobListing> jobs,
            JobSearchController.SearchFiltersRequest filters) {

        return jobs.stream()
                .filter(job -> filterByRoles(job, filters.getRoles()))
                .filter(job -> filterByLocation(job, filters.getLocations()))
                .filter(job -> filterByCompanies(job, filters.getCompanies()))
                .filter(job -> filterBySalary(job, filters.getSalaryRange()))
                .collect(Collectors.toList());
    }

    private boolean filterByRoles(JobSearchController.JobListing job, List<String> roles) {
        if (roles == null || roles.isEmpty()) {
            // If no specific roles selected, show all BTL/marketing/events related jobs
            String jobTitle = job.title.toLowerCase();
            String jobDesc = job.description.toLowerCase();
            return jobTitle.contains("marketing") || jobTitle.contains("btl") || 
                   jobTitle.contains("event") || jobTitle.contains("activation") ||
                   jobTitle.contains("operation") || jobTitle.contains("field") ||
                   jobDesc.contains("btl") || jobDesc.contains("experiential") || 
                   jobDesc.contains("activation") || jobDesc.contains("event");
        }
        return roles.stream().anyMatch(r -> {
            String roleRegex = r.toLowerCase();
            String jobTitle = job.title.toLowerCase();
            String jobDesc = job.description.toLowerCase();
            
            // Smart matching: check if role keyword appears in job title or description
            return jobTitle.contains(roleRegex) || 
                   jobDesc.contains(roleRegex) ||
                   // Also match general BTL professionals to BTL jobs
                   (roleRegex.contains("btl") && (jobTitle.contains("btl") || jobTitle.contains("marketing"))) ||
                   (roleRegex.contains("marketing") && (jobTitle.contains("marketing") || jobTitle.contains("btl"))) ||
                   (roleRegex.contains("event") && (jobTitle.contains("event") || jobTitle.contains("activation")));
        });
    }

    private boolean filterByLocation(JobSearchController.JobListing job, List<Map<String, String>> locations) {
        if (locations == null || locations.isEmpty()) return true;
        return locations.stream().anyMatch(loc ->
                job.location.toLowerCase().contains(loc.getOrDefault("city", "").toLowerCase()) ||
                        job.location.toLowerCase().contains(loc.getOrDefault("country", "").toLowerCase())
        );
    }

    private boolean filterByCompanies(JobSearchController.JobListing job, List<String> companies) {
        if (companies == null || companies.isEmpty()) return true;
        return companies.stream().anyMatch(c -> job.company.toLowerCase().contains(c.toLowerCase()));
    }

    private boolean filterBySalary(JobSearchController.JobListing job, Map<String, Integer> salaryRange) {
        if (salaryRange == null) return true;
        Integer min = salaryRange.get("min");
        Integer max = salaryRange.get("max");
        int jobMin = job.salary.getOrDefault("min", 0);
        int jobMax = job.salary.getOrDefault("max", 100);

        if (min != null && jobMax < min) return false;
        if (max != null && jobMin > max) return false;

        return true;
    }

    private List<JobSearchController.JobListing> deduplicateJobs(List<JobSearchController.JobListing> jobs) {
        // Remove duplicate job applications (same job, same company)
        return jobs.stream()
                .filter(j -> !j.status.equals("applied") && !j.status.equals("passed"))
                .collect(Collectors.toList());
    }

    private List<JobSearchController.JobListing> sortJobs(List<JobSearchController.JobListing> jobs, String sortBy) {
        if (sortBy == null) sortBy = "matchPercentage";

        switch (sortBy) {
            case "salary":
                return jobs.stream()
                        .sorted(Comparator.comparingInt((JobSearchController.JobListing j) -> j.salary.getOrDefault("max", 0)).reversed())
                        .collect(Collectors.toList());
            case "recentlyPosted":
                return jobs.stream()
                        .sorted(Comparator.comparingInt(j -> j.postedDaysAgo))
                        .collect(Collectors.toList());
            case "rating":
                return jobs.stream()
                        .sorted(Comparator.comparingDouble((JobSearchController.JobListing j) -> j.glassdoorRating).reversed())
                        .collect(Collectors.toList());
            default: // matchPercentage
                return jobs.stream()
                        .sorted(Comparator.comparingInt((JobSearchController.JobListing j) -> j.matchPercentage).reversed())
                        .collect(Collectors.toList());
        }
    }

    private Map<String, Integer> calculateFilterStats(List<JobSearchController.JobListing> jobs) {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("totalCount", jobs.size());
        stats.put("highMatch", (int) jobs.stream().filter(j -> j.matchPercentage >= 80).count());
        stats.put("mediumMatch", (int) jobs.stream().filter(j -> j.matchPercentage >= 60 && j.matchPercentage < 80).count());
        return stats;
    }

    private List<JobSearchController.JobListing> getMockJobs() {
        List<JobSearchController.JobListing> jobs = new ArrayList<>();

        // Job 1: Senior Manager BTL - Swiggy
        JobSearchController.JobListing job1 = new JobSearchController.JobListing();
        job1.id = 1L;
        job1.title = "Senior Manager - BTL & Brand Activations";
        job1.company = "Swiggy";
        job1.location = "Mumbai, India";
        job1.salary = new HashMap<String, Integer>() {{ put("min", 16); put("max", 25); }};
        job1.matchPercentage = 85;
        job1.postedDaysAgo = 2;
        job1.description = "Lead BTL campaigns, brand activations, field marketing team. Manage vendor relationships and on-ground executions. Experience in events and experiential marketing required.";
        job1.status = "new";
        job1.glassdoorRating = 4.0;
        job1.ambitionboxRating = 4.2;
        jobs.add(job1);

        // Job 2: AVP Marketing Operations - Zepto
        JobSearchController.JobListing job2 = new JobSearchController.JobListing();
        job2.id = 2L;
        job2.title = "Associate Vice President - Marketing Operations";
        job2.company = "Zepto";
        job2.location = "Bangalore, India";
        job2.salary = new HashMap<String, Integer>() {{ put("min", 20); put("max", 32); }};
        job2.matchPercentage = 82;
        job2.postedDaysAgo = 3;
        job2.description = "Strategic marketing operations role managing field teams, vendor relationships, and on-ground activations. Lead marketing process excellence and scalability initiatives for quick commerce growth.";
        job2.status = "new";
        job2.glassdoorRating = 3.9;
        job2.ambitionboxRating = 4.1;
        jobs.add(job2);

        // Job 3: Deputy General Manager - Publicis
        JobSearchController.JobListing job3 = new JobSearchController.JobListing();
        job3.id = 3L;
        job3.title = "Deputy General Manager - BTL Division";
        job3.company = "Publicis";
        job3.location = "Delhi, India";
        job3.salary = new HashMap<String, Integer>() {{ put("min", 18); put("max", 28); }};
        job3.matchPercentage = 88;
        job3.postedDaysAgo = 1;
        job3.description = "Lead BTL and events strategy for clients across FMCG, retail, and e-commerce. Manage client relationships, coordinate agency teams, and deliver experiential marketing campaigns.";
        job3.status = "new";
        job3.glassdoorRating = 4.2;
        job3.ambitionboxRating = 4.3;
        jobs.add(job3);

        // Job 4: Regional Marketing Manager - Big Basket
        JobSearchController.JobListing job4 = new JobSearchController.JobListing();
        job4.id = 4L;
        job4.title = "Regional Marketing Manager - Field Operations";
        job4.company = "Big Basket";
        job4.location = "Hyderabad, India";
        job4.salary = new HashMap<String, Integer>() {{ put("min", 14); put("max", 22); }};
        job4.matchPercentage = 78;
        job4.postedDaysAgo = 5;
        job4.description = "Drive regional marketing strategy, manage field teams, coordinate local brand activations. Focus on BTL campaigns and direct customer engagement programs.";
        job4.status = "new";
        job4.glassdoorRating = 3.8;
        job4.ambitionboxRating = 3.9;
        jobs.add(job4);

        // Job 5: Head of Field Marketing - Urban Company
        JobSearchController.JobListing job5 = new JobSearchController.JobListing();
        job5.id = 5L;
        job5.title = "Head of Field Marketing";
        job5.company = "Urban Company";
        job5.location = "Mumbai, India";
        job5.salary = new HashMap<String, Integer>() {{ put("min", 15); put("max", 26); }};
        job5.matchPercentage = 80;
        job5.postedDaysAgo = 4;
        job5.description = "Oversee field marketing teams across regions, manage on-ground activations, coordinate with vendor ecosystem. Experience in events and experiential marketing essential.";
        job5.status = "new";
        job5.glassdoorRating = 3.7;
        job5.ambitionboxRating = 3.8;
        jobs.add(job5);

        // Job 6: AVP Client Servicing - Shobiz Group
        JobSearchController.JobListing job6 = new JobSearchController.JobListing();
        job6.id = 6L;
        job6.title = "Associate Vice President - Client Servicing";
        job6.company = "Shobiz Group";
        job6.location = "Mumbai, India";
        job6.salary = new HashMap<String, Integer>() {{ put("min", 13); put("max", 21); }};
        job6.matchPercentage = 75;
        job6.postedDaysAgo = 6;
        job6.description = "Manage key client accounts, coordinate BTL and experiential marketing campaigns, ensure on-time delivery. Agency-side opportunity with exposure to diverse clients and campaigns.";
        job6.status = "new";
        job6.glassdoorRating = 3.9;
        job6.ambitionboxRating = 4.0;
        jobs.add(job6);

        // Job 7: Marketing Operations Manager - Blinkit
        JobSearchController.JobListing job7 = new JobSearchController.JobListing();
        job7.id = 7L;
        job7.title = "Marketing Operations Manager";
        job7.company = "Blinkit";
        job7.location = "Mumbai, India";
        job7.salary = new HashMap<String, Integer>() {{ put("min", 12); put("max", 20); }};
        job7.matchPercentage = 72;
        job7.postedDaysAgo = 7;
        job7.description = "Manage field operations, coordinate on-ground marketing activities, vendor management. Support rapid expansion through efficient field execution and activation campaigns.";
        job7.status = "new";
        job7.glassdoorRating = 3.6;
        job7.ambitionboxRating = 3.7;
        jobs.add(job7);

        // Job 8: Brand Activation Lead - MyGate
        JobSearchController.JobListing job8 = new JobSearchController.JobListing();
        job8.id = 8L;
        job8.title = "Brand Activation Lead";
        job8.company = "MyGate";
        job8.location = "Bangalore, India";
        job8.salary = new HashMap<String, Integer>() {{ put("min", 14); put("max", 19); }};
        job8.matchPercentage = 76;
        job8.postedDaysAgo = 3;
        job8.description = "Lead brand activation campaigns across residential communities. Manage on-ground executions, create experiential marketing programs, coordinate with societies and vendors.";
        job8.status = "new";
        job8.glassdoorRating = 3.8;
        job8.ambitionboxRating = 3.9;
        jobs.add(job8);

        // Job 9: Experiential Marketing Manager - Percept
        JobSearchController.JobListing job9 = new JobSearchController.JobListing();
        job9.id = 9L;
        job9.title = "Manager - Experiential Marketing";
        job9.company = "Percept";
        job9.location = "Delhi, India";
        job9.salary = new HashMap<String, Integer>() {{ put("min", 13); put("max", 20); }};
        job9.matchPercentage = 79;
        job9.postedDaysAgo = 2;
        job9.description = "Design and execute experiential marketing events, manage event operations, coordinate vendor and agency relationships. Focus on consumer engagement and brand experiences.";
        job9.status = "new";
        job9.glassdoorRating = 4.1;
        job9.ambitionboxRating = 4.2;
        jobs.add(job9);

        // Job 10: Vendor Operations Manager - Zomato
        JobSearchController.JobListing job10 = new JobSearchController.JobListing();
        job10.id = 10L;
        job10.title = "Vendor Operations Manager - Field Marketing";
        job10.company = "Zomato";
        job10.location = "NCR, India";
        job10.salary = new HashMap<String, Integer>() {{ put("min", 15); put("max", 23); }};
        job10.matchPercentage = 74;
        job10.postedDaysAgo = 4;
        job10.description = "Manage vendor ecosystem, coordinate field marketing activities, execute on-ground promotional campaigns. Support food delivery and restaurant partnership growth through effective marketing ops.";
        job10.status = "new";
        job10.glassdoorRating = 4.0;
        job10.ambitionboxRating = 4.1;
        jobs.add(job10);

        // Job 11: Senior Manager - Laqshya Media Group
        JobSearchController.JobListing job11 = new JobSearchController.JobListing();
        job11.id = 11L;
        job11.title = "Senior Manager - BTL Solutions";
        job11.company = "Laqshya Media Group";
        job11.location = "Mumbai, India";
        job11.salary = new HashMap<String, Integer>() {{ put("min", 17); put("max", 26); }};
        job11.matchPercentage = 81;
        job11.postedDaysAgo = 1;
        job11.description = "Lead BTL and integrated marketing solutions for diverse clients. Manage project execution, client relationships, and team coordination. Strong background in experiential marketing required.";
        job11.status = "new";
        job11.glassdoorRating = 4.1;
        job11.ambitionboxRating = 4.2;
        jobs.add(job11);

        // Job 12: Event Marketing Manager - Dentsu X
        JobSearchController.JobListing job12 = new JobSearchController.JobListing();
        job12.id = 12L;
        job12.title = "Event Marketing Manager";
        job12.company = "Dentsu X";
        job12.location = "Delhi, India";
        job12.salary = new HashMap<String, Integer>() {{ put("min", 13); put("max", 19); }};
        job12.matchPercentage = 73;
        job12.postedDaysAgo = 5;
        job12.description = "Executive events and experiential marketing campaigns for premium clients. Manage event logistics, vendor coordination, and on-ground execution. Agency experience preferred.";
        job12.status = "new";
        job12.glassdoorRating = 4.0;
        job12.ambitionboxRating = 4.1;
        jobs.add(job12);

        return jobs;
    }

    private String generateFullDescription(JobSearchController.JobListing job) {
        return "Full job description for: " + job.title + " at " + job.company + "\n\n" +
                "Location: " + job.location + "\n" +
                "Salary: ₹" + job.salary.get("min") + "-" + job.salary.get("max") + " LPA\n\n" +
                "Responsibilities:\n" +
                "- Lead BTL and experiential marketing programs\n" +
                "- Manage brand activations across regions\n" +
                "- Work with agencies and vendor partners\n\n" +
                "Requirements:\n" +
                "- 8-10+ years in marketing/BTL\n" +
                "- Team management experience\n" +
                "- Event planning expertise";
    }

    private List<String> getRequiredSkills(String jobTitle) {
        return Arrays.asList(
                "BTL Strategy",
                "Event Management",
                "Team Leadership",
                "Vendor Management",
                "Campaign Planning"
        );
    }

    private List<String> extractKeywords(String text) {
        // Simple keyword extraction (in production, use NLP)
        return Arrays.asList(
                "BTL", "Events", "Marketing", "Team", "Strategy",
                "Brand", "Activations", "Campaign", "Vendor", "Management"
        );
    }

    private List<String> matchKeywords(String cvContent, List<String> keywords) {
        return keywords.stream()
                .filter(k -> cvContent.toLowerCase().contains(k.toLowerCase()))
                .collect(Collectors.toList());
    }

    private String tailorCVWithKeywords(String jobDescription, List<String> keywords) {
        // Mock tailoring - in production, would reorder CV sections, emphasize keywords, etc.
        return "Tailored CV emphasizing: " + String.join(", ", keywords);
    }

    private List<JobSearchController.CourseRecommendation> getFreeCoursesForSkills(List<String> skills) {
        List<JobSearchController.CourseRecommendation> courses = new ArrayList<>();
        courses.add(new JobSearchController.CourseRecommendation(
                "Digital Marketing Fundamentals",
                "Coursera",
                "Learn foundational digital marketing concepts",
                20,
                true,
                0
        ));
        return courses;
    }

    private List<JobSearchController.CourseRecommendation> getPaidCoursesForSkills(List<String> skills) {
        List<JobSearchController.CourseRecommendation> courses = new ArrayList<>();
        courses.add(new JobSearchController.CourseRecommendation(
                "Advanced Marketing Analytics",
                "Udemy",
                "Master data-driven marketing strategy",
                40,
                false,
                999
        ));
        return courses;
    }
}
