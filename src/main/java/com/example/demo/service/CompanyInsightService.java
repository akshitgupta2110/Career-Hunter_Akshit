package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class CompanyInsightService {
    
    @Autowired private CompanyInsightRepository companyInsightRepository;
    @Autowired private JobListingRepository jobListingRepository;
    
    /**
     * Fetch or generate company insights from Glassdoor, AmbitionBox, etc. (Phase 3)
     */
    public CompanyInsight getCompanyInsight(String companyName) {
        CompanyInsight existing = companyInsightRepository.findByCompanyName(companyName);
        if (existing != null) {
            return existing;
        }
        
        // Generate placeholder insights (would integrate with APIs in production)
        CompanyInsight insight = generateMockInsight(companyName);
        return companyInsightRepository.save(insight);
    }
    
    /**
     * Generate mock insights (placeholder for API integration)
     * In production: fetch from Glassdoor API, AmbitionBox API, etc.
     */
    private CompanyInsight generateMockInsight(String companyName) {
        CompanyInsight insight = new CompanyInsight();
        insight.setCompanyName(companyName);
        
        // Mock ratings
        insight.setGlassdoorRating(4.0);
        insight.setGlassdoorReviews(200);
        insight.setAmbitionBoxRating(3.8);
        insight.setAmbitionBoxReviews(150);
        
        // Mock description
        insight.setCultureDescription("Fast-paced, innovation-driven organization");
        
        // Mock pros/cons
        insight.setPros("Good growth opportunities, Learning culture, Competitive salary");
        insight.setCons("Long work hours, Limited work-life balance");
        
        // Mock signals
        insight.setRedFlags("High employee turnover mentioned in reviews");
        insight.setPositiveSignals("Strong promotion from within policy");
        
        // Mock salary range
        insight.setTypicalSalaryMin(15);
        insight.setTypicalSalaryMax(25);
        insight.setSalaryCurrency("LPA");
        
        insight.setLastUpdatedAt(java.time.LocalDateTime.now());
        
        return insight;
    }
    
    /**
     * Analyze company reviews for red flags
     */
    public Map<String, Object> analyzeCompanyFit(Long jobId, Long profileId) {
        JobListing job = jobListingRepository.findById(jobId).orElseThrow();
        CompanyInsight insight = getCompanyInsight(job.getCompanyName());
        
        Map<String, Object> analysis = new HashMap<>();
        analysis.put("company", job.getCompanyName());
        analysis.put("rating", insight.getGlassdoorRating());
        analysis.put("reviews", insight.getGlassdoorReviews());
        analysis.put("cultureDescription", insight.getCultureDescription());
        
        // Red flags analysis
        List<String> redFlags = new ArrayList<>();
        if (insight.getGlassdoorRating() != null && insight.getGlassdoorRating() < 3.0) {
            redFlags.add("Low Glassdoor rating (" + insight.getGlassdoorRating() + "/5)");
        }
        if (insight.getRedFlags() != null && !insight.getRedFlags().isEmpty()) {
            redFlags.add(insight.getRedFlags());
        }
        analysis.put("redFlags", redFlags);
        
        // Positive signals
        List<String> positives = new ArrayList<>();
        if (insight.getPositiveSignals() != null && !insight.getPositiveSignals().isEmpty()) {
            positives.add(insight.getPositiveSignals());
        }
        if (insight.getGlassdoorRating() != null && insight.getGlassdoorRating() >= 4.0) {
            positives.add("Highly rated workplace");
        }
        analysis.put("positiveSignals", positives);
        
        // Salary insight
        Map<String, Object> salaryInsight = new HashMap<>();
        salaryInsight.put("typical_min", insight.getTypicalSalaryMin());
        salaryInsight.put("typical_max", insight.getTypicalSalaryMax());
        salaryInsight.put("currency", insight.getSalaryCurrency());
        analysis.put("salaryInsight", salaryInsight);
        
        return analysis;
    }
    
    /**
     * Generate company culture score based on reviews
     */
    public Integer calculateCultureScore(CompanyInsight insight) {
        if (insight.getGlassdoorRating() == null || insight.getAmbitionBoxRating() == null) {
            return 50; // neutral
        }
        
        Double avgRating = (insight.getGlassdoorRating() + insight.getAmbitionBoxRating()) / 2.0;
        Integer score = (int) (avgRating * 20); // Convert 0-5 scale to 0-100
        
        return score;
    }
}
