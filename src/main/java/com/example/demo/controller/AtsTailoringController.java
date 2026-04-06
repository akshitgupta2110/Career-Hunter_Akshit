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
@RequestMapping("/api/v1/ats")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class AtsTailoringController {
    
    @Autowired private AtsTailoringService atsTailoringService;
    @Autowired private JobApplicationRepository jobApplicationRepository;
    @Autowired private ParsedCvVersionRepository cvVersionRepository;
    @Autowired private JobListingRepository jobListingRepository;
    
    /**
     * PHASE 2: Generate tailored CV for job posting
     */
    @PostMapping("/tailor-cv")
    public ResponseEntity<Map<String, Object>> tailorCv(@RequestParam Long profileId,
                                                        @RequestParam Long jobId,
                                                        @RequestParam Long baseCvId) {
        try {
            JobListing job = jobListingRepository.findById(jobId).orElseThrow();
            ParsedCvVersion baseCv = cvVersionRepository.findById(baseCvId).orElseThrow();
            
            ParsedCvVersion tailoredCv = atsTailoringService.generateTailoredCv(profileId, job, baseCv);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("cvId", tailoredCv.getId());
            response.put("atsScore", tailoredCv.getAtsScore());
            response.put("atsAnalysis", tailoredCv.getAtsAnalysis());
            response.put("tailorTarget", tailoredCv.getTailorTarget());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "error", e.getMessage()));
        }
    }
    
    /**
     * PHASE 2: Apply with tailored CV
     */
    @PostMapping("/apply")
    public ResponseEntity<Map<String, Object>> applyWithTailoredCv(@RequestParam Long profileId,
                                                                    @RequestParam Long jobId,
                                                                    @RequestParam Long tailoredCvId) {
        try {
            CandidateProfile profile = new CandidateProfile();
            profile.setId(profileId);
            
            JobListing job = jobListingRepository.findById(jobId).orElseThrow();
            
            JobApplication application = new JobApplication();
            application.setProfile(profile);
            application.setJobListing(job);
            application.setStatus("APPLIED");
            application.setAppliedAt(java.time.LocalDateTime.now());
            
            ParsedCvVersion cv = cvVersionRepository.findById(tailoredCvId).orElseThrow();
            application.setTailoredCv(cv);
            application.setAtsScore(cv.getAtsScore());
            
            // Calculate success probability
            Double probability = atsTailoringService.calculateSuccessProbability(application);
            application.setProbabilityOfSuccess(probability);
            
            JobApplication saved = jobApplicationRepository.save(application);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("applicationId", saved.getId());
            response.put("atsScore", saved.getAtsScore());
            response.put("probabilityOfSuccess", saved.getProbabilityOfSuccess());
            response.put("message", "Application submitted successfully!");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "error", e.getMessage()));
        }
    }
}
