package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class InterviewPrepService {
    
    @Autowired private InterviewPrepRepository interviewPrepRepository;
    
    /**
     * Generate interview questions for a specific role (Phase 3 Nice-to-have)
     */
    public List<InterviewQuestion> generateInterviewQuestions(String roleTitle, String roleLevel) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        // Behavioral questions
        questions.add(new InterviewQuestion(
            "Tell us about your most significant achievement in your current/last role.",
            "Assesses impact, ownership, and quantifiable results",
            "Both"
        ));
        
        questions.add(new InterviewQuestion(
            "Describe a time when you had to manage a difficult client or stakeholder.",
            "Tests client management and interpersonal skills",
            "Client-facing"
        ));
        
        // Role-specific questions
        if (roleTitle.toLowerCase().contains("manager")) {
            questions.add(new InterviewQuestion(
                "How would you approach building and leading a high-performing team?",
                "Leadership and team management",
                "Technical"
            ));
            
            questions.add(new InterviewQuestion(
                "Describe your approach to performance management and employee development.",
                "People management skills",
                "Both"
            ));
        }
        
        if (roleTitle.toLowerCase().contains("btl") || roleTitle.toLowerCase().contains("marketing")) {
            questions.add(new InterviewQuestion(
                "Walk us through a BTL campaign you've executed from ideation to execution.",
                "Domain expertise in BTL",
                "Technical"
            ));
            
            questions.add(new InterviewQuestion(
                "How do you measure ROI on marketing activations?",
                "Analytics and metrics understanding",
                "Technical"
            ));
        }
        
        return questions;
    }
    
    /**
     * Record interview practice attempt
     */
    public InterviewPrep recordPracticeAttempt(Long profileId, String roleTitle, String response, 
                                              Integer attemptNumber) {
        InterviewPrep prep = new InterviewPrep();
        CandidateProfile profile = new CandidateProfile();
        profile.setId(profileId);
        
        prep.setProfile(profile);
        prep.setRoleName(roleTitle);
        prep.setCandidateTextResponse(response);
        prep.setAttemptNumber(attemptNumber);
        prep.setPracticedAt(LocalDateTime.now());
        
        // Generate AI feedback
        String feedback = generateFeedback(response);
        prep.setAiFeedback(feedback);
        
        // Score the response
        Integer contentScore = scoreContent(response);
        Integer deliveryScore = scoreDelivery(response);
        Integer confidenceScore = scoreConfidence(response);
        
        prep.setContentScore(contentScore);
        prep.setDeliveryScore(deliveryScore);
        prep.setConfidenceScore(confidenceScore);
        
        return interviewPrepRepository.save(prep);
    }
    
    /**
     * Generate AI-driven feedback on interview response
     */
    private String generateFeedback(String response) {
        StringBuilder feedback = new StringBuilder();
        
        feedback.append("FEEDBACK:\n");
        
        // Check for STAR method usage
        boolean hasSituation = response.toLowerCase().contains("situation") || response.toLowerCase().contains("when");
        boolean hasTask = response.toLowerCase().contains("task") || response.toLowerCase().contains("responsible");
        boolean hasAction = response.toLowerCase().contains("action") || response.toLowerCase().contains("did");
        boolean hasResult = response.toLowerCase().contains("result") || response.toLowerCase().contains("outcome");
        
        if (hasSituation && hasTask && hasAction && hasResult) {
            feedback.append("✓ Good use of STAR method structure.\n");
        } else {
            feedback.append("• Consider using STAR method: Situation, Task, Action, Result.\n");
        }
        
        // Check for quantifiable results
        if (response.matches(".*\\d+%.*")) {
            feedback.append("✓ Good use of metrics and quantifiable results.\n");
        } else {
            feedback.append("• Add numbers/metrics to make impact more tangible.\n");
        }
        
        // Check length
        String[] words = response.split("\\s+");
        if (words.length < 50) {
            feedback.append("• Response could be more detailed and comprehensive.\n");
        } else if (words.length > 300) {
            feedback.append("• Consider being more concise; aim for 2-3 minutes speaking time.\n");
        } else {
            feedback.append("✓ Response length is appropriate.\n");
        }
        
        return feedback.toString();
    }
    
    /**
     * Score content quality (0-100)
     */
    private Integer scoreContent(String response) {
        int score = 50;
        
        // Bonus for structure
        if (response.toLowerCase().contains("situation")) score += 10;
        if (response.toLowerCase().contains("action")) score += 10;
        if (response.toLowerCase().contains("result")) score += 10;
        
        // Bonus for detail
        if (response.length() > 150) score += 10;
        String[] words = response.split("\\s+");
        if (words.length > 100) score += 10;
        
        return Math.min(100, score);
    }
    
    /**
     * Score delivery quality (0-100)
     *  Placeholder - would analyze tone, grammar, clarity
     */
    private Integer scoreDelivery(String response) {
        int score = 60;
        
        // Grammar/spelling
        long errors = response.split("\\s+").length > 0 ? 0 : 1;
        score = (int) Math.max(40, score - (errors * 5));
        
        return Math.min(100, score);
    }
    
    /**
     * Score confidence level (0-100)
     * Placeholder - would analyze audio/video in production
     */
    private Integer scoreConfidence(String response) {
        int score = 65;
        
        // Check for hedging language
        if (response.toLowerCase().contains("i think") || response.toLowerCase().contains("might")) {
            score -= 10;
        }
        
        return Math.min(100, Math.max(0, score));
    }
}

/**
 * DTO for interview questions
 */
class InterviewQuestion {
    private String question;
    private String evaluationCriteria;
    private String category;
    
    public InterviewQuestion(String question, String criteria, String category) {
        this.question = question;
        this.evaluationCriteria = criteria;
        this.category = category;
    }
    
    public String getQuestion() { return question; }
    public String getEvaluationCriteria() { return evaluationCriteria; }
    public String getCategory() { return category; }
}
