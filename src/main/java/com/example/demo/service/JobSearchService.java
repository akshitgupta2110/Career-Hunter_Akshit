package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class JobSearchService {
    
    @Autowired private JobListingRepository jobListingRepository;
    @Autowired private JobApplicationRepository jobApplicationRepository;
    
    /**
     * Search jobs with multiple filters (Phase 2)
     */
    public List<JobListing> searchJobs(JobSearchCriteria criteria) {
        List<JobListing> allJobs = jobListingRepository.findAll();
        
        return allJobs.stream()
            .filter(job -> matchesCriteria(job, criteria))
            .sorted(compareBySalary(criteria.isSortBySalary()))
            .collect(Collectors.toList());
    }
    
    /**
     * Check if job matches search criteria
     */
    private boolean matchesCriteria(JobListing job, JobSearchCriteria criteria) {
        // Location filter
        if (criteria.getLocations() != null && !criteria.getLocations().isEmpty()) {
            boolean locationMatch = criteria.getLocations().stream()
                .anyMatch(loc -> job.getJobLocation().equalsIgnoreCase(loc) || 
                                job.getJobCountry().equalsIgnoreCase(loc));
            if (!locationMatch && !criteria.isOpenToRelocation()) return false;
        }
        
        // Remote filter
        if (criteria.isRemoteOnly() && !job.getIsRemote()) return false;
        if (criteria.isHybridOnly() && !job.getIsHybrid()) return false;
        
        // Salary filter
        if (criteria.getMinSalary() != null && (job.getSalaryMin() == null || job.getSalaryMin() < criteria.getMinSalary())) {
            return false;
        }
        
        // Role titles filter
        if (criteria.getRoleTitles() != null && !criteria.getRoleTitles().isEmpty()) {
            boolean roleMatch = criteria.getRoleTitles().stream()
                .anyMatch(role -> job.getJobTitle().toLowerCase().contains(role.toLowerCase()));
            if (!roleMatch) return false;
        }
        
        // Company filter
        if (criteria.getCompanies() != null && !criteria.getCompanies().isEmpty()) {
            boolean companyMatch = criteria.getCompanies().stream()
                .anyMatch(comp -> job.getCompanyName().equalsIgnoreCase(comp));
            if (!companyMatch) return false;
        }
        
        // Tech stack filter
        if (criteria.getRequiredSkills() != null && !criteria.getRequiredSkills().isEmpty()) {
            boolean skillMatch = criteria.getRequiredSkills().stream()
                .anyMatch(skill -> job.getRequiredSkills().stream()
                    .anyMatch(jobSkill -> jobSkill.toLowerCase().contains(skill.toLowerCase())));
            if (!skillMatch) return false;
        }
        
        // Industry filter
        if (criteria.getIndustries() != null && !criteria.getIndustries().isEmpty()) {
            boolean industryMatch = criteria.getIndustries().stream()
                .anyMatch(ind -> job.getCompanyIndustry().equalsIgnoreCase(ind));
            if (!industryMatch) return false;
        }
        
        return true;
    }
    
    /**
     * Comparator for sorting
     */
    private Comparator<JobListing> compareBySalary(boolean ascending) {
        return (j1, j2) -> {
            Integer s1 = j1.getSalaryMax() != null ? j1.getSalaryMax() : 0;
            Integer s2 = j2.getSalaryMax() != null ? j2.getSalaryMax() : 0;
            return ascending ? s1.compareTo(s2) : s2.compareTo(s1);
        };
    }
    
    /**
     * Save job for later
     */
    public JobApplication saveJob(Long profileId, Long jobId) {
        CandidateProfile profile = new CandidateProfile();
        profile.setId(profileId);
        
        JobListing job = jobListingRepository.findById(jobId).orElseThrow();
        
        JobApplication application = new JobApplication();
        application.setProfile(profile);
        application.setJobListing(job);
        application.setStatus("SAVED");
        application.setSavedAt(java.time.LocalDateTime.now());
        
        return jobApplicationRepository.save(application);
    }
    
    /**
     * Get saved/applied jobs for profile
     */
    public Map<String, List<JobApplication>> getApplicationsGroupedByStatus(Long profileId) {
        List<JobApplication> applications = jobApplicationRepository.findByProfileId(profileId);
        
        return applications.stream()
            .collect(Collectors.groupingBy(app -> app.getStatus().toString()));
    }
}
