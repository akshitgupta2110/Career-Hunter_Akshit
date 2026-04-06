package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.example.demo.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/jobs")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class JobSearchController {
    
    @Autowired private JobSearchService jobSearchService;
    @Autowired private JobListingRepository jobListingRepository;
    @Autowired private JobApplicationRepository jobApplicationRepository;
    @Autowired private AtsTailoringService atsTailoringService;
    @Autowired private CompanyInsightService companyInsightService;
    
    /**
     * PHASE 2: Search jobs with filters
     */
    @PostMapping("/search")
    public ResponseEntity<Map<String, Object>> searchJobs(@RequestBody JobSearchCriteria criteria) {
        try {
            List<JobListing> results = jobSearchService.searchJobs(criteria);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("totalResults", results.size());
            response.put("jobs", results);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "error", e.getMessage()));
        }
    }
    
    /**
     * PHASE 2: Get job details with ATS tailoring option
     */
    @GetMapping("/{jobId}")
    public ResponseEntity<Map<String, Object>> getJobDetails(@PathVariable Long jobId,
                                                             @RequestParam Long profileId) {
        try {
            JobListing job = jobListingRepository.findById(jobId).orElseThrow();
            
            Map<String, Object> details = new HashMap<>();
            details.put("job", job);
            
            // Add company insights
            Map<String, Object> companyAnalysis = companyInsightService.analyzeCompanyFit(jobId, profileId);
            details.put("companyInsights", companyAnalysis);
            
            return ResponseEntity.ok(details);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "error", e.getMessage()));
        }
    }
    
    /**
     * PHASE 2: Save job for later
     */
    @PostMapping("/{jobId}/save")
    public ResponseEntity<Map<String, Object>> saveJob(@PathVariable Long jobId,
                                                       @RequestParam Long profileId) {
        try {
            JobApplication application = jobSearchService.saveJob(profileId, jobId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("applicationId", application.getId());
            response.put("status", "SAVED");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "error", e.getMessage()));
        }
    }
    
    /**
     * PHASE 2: Get user's saved/applied jobs
     */
    @GetMapping("/applications/{profileId}")
    public ResponseEntity<Map<String, List<JobApplication>>> getUserApplications(@PathVariable Long profileId) {
        try {
            Map<String, List<JobApplication>> grouped = jobSearchService.getApplicationsGroupedByStatus(profileId);
            return ResponseEntity.ok(grouped);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("SAVED", new ArrayList<>()));
        }
    }
}
