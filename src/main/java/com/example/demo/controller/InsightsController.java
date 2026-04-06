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
@RequestMapping("/api/v1/insights")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class InsightsController {
    
    @Autowired private CompanyInsightService companyInsightService;
    @Autowired private InterviewPrepService interviewPrepService;
    
    /**
     * PHASE 3: Get company insights
     */
    @GetMapping("/company/{companyName}")
    public ResponseEntity<Map<String, Object>> getCompanyInsight(@PathVariable String companyName) {
        try {
            CompanyInsight insight = companyInsightService.getCompanyInsight(companyName);
            Integer cultureScore = companyInsightService.calculateCultureScore(insight);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("company", insight.getCompanyName());
            response.put("ratings", Map.of(
                "glassdoor", insight.getGlassdoorRating(),
                "ambitionBox", insight.getAmbitionBoxRating()
            ));
            response.put("cultureScore", cultureScore);
            response.put("culture", insight.getCultureDescription());
            response.put("pros", insight.getPros());
            response.put("cons", insight.getCons());
            response.put("redFlags", insight.getRedFlags());
            response.put("positiveSignals", insight.getPositiveSignals());
            response.put("salaryRange", Map.of(
                "min", insight.getTypicalSalaryMin(),
                "max", insight.getTypicalSalaryMax(),
                "currency", insight.getSalaryCurrency()
            ));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "error", e.getMessage()));
        }
    }
    
    /**
     * PHASE 3: Generate interview questions for role
     */
    @GetMapping("/interview-prep/questions")
    public ResponseEntity<Map<String, Object>> getInterviewQuestions(@RequestParam String roleTitle,
                                                                     @RequestParam String roleLevel) {
        try {
            List<?> questions = interviewPrepService.generateInterviewQuestions(roleTitle, roleLevel);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("roleTitle", roleTitle);
            response.put("roleLevel", roleLevel);
            response.put("questions", questions);
            response.put("totalQuestions", questions.size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "error", e.getMessage()));
        }
    }
    
    /**
     * PHASE 3: Record practice attempt
     */
    @PostMapping("/interview-prep/record")
    public ResponseEntity<Map<String, Object>> recordPractice(@RequestParam Long profileId,
                                                              @RequestParam String roleTitle,
                                                              @RequestBody Map<String, String> request) {
        try {
            String response = request.get("response");
            Integer attemptNumber = Integer.parseInt(request.getOrDefault("attemptNumber", "1"));
            
            InterviewPrep prep = interviewPrepService.recordPracticeAttempt(profileId, roleTitle, response, attemptNumber);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("prepId", prep.getId());
            result.put("feedback", prep.getAiFeedback());
            result.put("scores", Map.of(
                "content", prep.getContentScore(),
                "delivery", prep.getDeliveryScore(),
                "confidence", prep.getConfidenceScore()
            ));
            result.put("overallScore", (prep.getContentScore() + prep.getDeliveryScore() + prep.getConfidenceScore()) / 3);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "error", e.getMessage()));
        }
    }
}
