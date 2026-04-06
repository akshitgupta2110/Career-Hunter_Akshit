package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.example.demo.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/api/v1/profile")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class CandidateProfileController {
    
    @Autowired private CandidateProfileRepository profileRepository;
    @Autowired private ExperienceRepository experienceRepository;
    @Autowired private EducationRepository educationRepository;
    @Autowired private SkillRepository skillRepository;
    @Autowired private CvParsingService cvParsingService;
    @Autowired private ProfileGenerationService profileGenerationService;
    @Autowired private RoleMatchingService roleMatchingService;
    
    /**
     * Create or get candidate profile
     */
    @PostMapping("/create")
    public ResponseEntity<CandidateProfile> createProfile(@RequestBody CandidateProfile profile) {
        CandidateProfile existing = profileRepository.findByEmail(profile.getEmail());
        if (existing != null) {
            return ResponseEntity.ok(existing);
        }
        CandidateProfile saved = profileRepository.save(profile);
        return ResponseEntity.ok(saved);
    }
    
    /**
     * Get profile by ID
     */
    @Transactional
    @GetMapping("/{profileId}")
    public ResponseEntity<?> getProfile(@PathVariable Long profileId) {
        try {
            CandidateProfile profile = profileRepository.findById(profileId).orElse(null);
            if (profile == null) {
                return ResponseEntity.ok(new HashMap<>());
            }
            
            // Create a simple response object without lazy loading issues
            Map<String, Object> response = new HashMap<>();
            response.put("id", profile.getId());
            response.put("name", profile.getName());
            response.put("email", profile.getEmail());
            response.put("phone", profile.getPhone());
            response.put("yearOfExperience", profile.getYearOfExperience());
            response.put("currentCtc", profile.getCurrentCtc());
            response.put("expectedCtc", profile.getExpectedCtc());
            response.put("primaryLocation", profile.getPrimaryLocation());
            response.put("careerLevel", profile.getCareerLevel());
            response.put("openToRemote", profile.getOpenToRemote());
            response.put("baseCvSummary", profile.getBaseCvSummary());
            response.put("linkedinUrl", profile.getLinkedinUrl());
            
            // Load related data
            List<Experience> experiences = experienceRepository.findByProfileId(profileId);
            List<Education> educations = educationRepository.findByProfileId(profileId);
            List<Skill> skills = skillRepository.findByProfileId(profileId);
            
            response.put("experiences", experiences);
            response.put("educations", educations);
            response.put("skills", skills);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * Update profile metadata (CTC, location, preferences)
     */
    @PutMapping("/{profileId}")
    public ResponseEntity<CandidateProfile> updateProfile(@PathVariable Long profileId, 
                                                          @RequestBody CandidateProfile updates) {
        CandidateProfile profile = profileRepository.findById(profileId).orElseThrow();
        
        if (updates.getCurrentCtc() != null) profile.setCurrentCtc(updates.getCurrentCtc());
        if (updates.getExpectedCtc() != null) profile.setExpectedCtc(updates.getExpectedCtc());
        if (updates.getPrimaryLocation() != null) profile.setPrimaryLocation(updates.getPrimaryLocation());
        if (updates.getPreferredLocations() != null) profile.setPreferredLocations(updates.getPreferredLocations());
        if (updates.getOpenToRemote() != null) profile.setOpenToRemote(updates.getOpenToRemote());
        if (updates.getOpenToRelocation() != null) profile.setOpenToRelocation(updates.getOpenToRelocation());
        if (updates.getCareerLevel() != null) profile.setCareerLevel(updates.getCareerLevel());
        
        CandidateProfile saved = profileRepository.save(profile);
        return ResponseEntity.ok(saved);
    }
    
    /**
     * PHASE 1: Upload and parse CV
     */
    @PostMapping("/{profileId}/upload-cv")
    public ResponseEntity<Map<String, Object>> uploadCv(@PathVariable Long profileId,
                                                          @RequestParam("file") MultipartFile file) {
        try {
            CandidateProfile profile = profileRepository.findById(profileId).orElseThrow();
            ParsedCvVersion cvVersion = cvParsingService.parseCvFile(file, profile);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("cvId", cvVersion.getId());
            response.put("fileName", cvVersion.getFileName());
            response.put("fileType", cvVersion.getFileType());
            response.put("extractedSummary", cvVersion.getExtractedText().substring(0, Math.min(500, cvVersion.getExtractedText().length())) + "...");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "error", e.getMessage()));
        }
    }
    
    /**
     * PHASE 1: Generate base CV summary
     */
    @PostMapping("/{profileId}/generate-base-cv")
    public ResponseEntity<Map<String, Object>> generateBaseCv(@PathVariable Long profileId) {
        try {
            String baseCvSummary = profileGenerationService.generateBaseCvSummary(profileId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("baseCvSummary", baseCvSummary);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "error", e.getMessage()));
        }
    }
    
    /**
     * PHASE 1: Generate role recommendations
     */
    @PostMapping("/{profileId}/generate-role-matches")
    public ResponseEntity<Map<String, Object>> generateRoleMatches(@PathVariable Long profileId) {
        try {
            List<RoleMatch> matches = roleMatchingService.generateRoleMatches(profileId);
            
            // Group by bucket
            Map<String, List<RoleMatch>> grouped = new HashMap<>();
            grouped.put("SWEET_SPOT", new ArrayList<>());
            grouped.put("ADJACENT", new ArrayList<>());
            grouped.put("POSSIBLE", new ArrayList<>());
            grouped.put("AVOID", new ArrayList<>());
            
            for (RoleMatch match : matches) {
                grouped.get(match.getBucket().toString()).add(match);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("roleMatches", grouped);
            response.put("totalMatches", matches.size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "error", e.getMessage()));
        }
    }
    
    /**
     * PHASE 1: Get all CV versions
     */
    @GetMapping("/{profileId}/cv-versions")
    public ResponseEntity<List<ParsedCvVersion>> getCvVersions(@PathVariable Long profileId) {
        List<ParsedCvVersion> versions = profileRepository.findById(profileId)
            .orElseThrow()
            .getCvVersions();
        return ResponseEntity.ok(versions);
    }
}
