package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/cv")
@CrossOrigin(origins = "*")
public class CVAnalysisController {

    @Autowired
    private IntelligentCVAnalysisService intelligentCVAnalysisService;

    @Autowired
    private CVParsingService cvParsingService;

    /**
     * Generate intelligent base CV from uploaded CVs and LinkedIn profile
     */
    @PostMapping("/generate-intelligent-base-cv")
    public ResponseEntity<?> generateIntelligentBaseCV(@RequestBody GenerateBaseCVRequest request) {
        try {
            // Validate input
            if (request.getCvFileNames() == null || request.getCvFileNames().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("At least one CV must be uploaded"));
            }

            if (request.getLinkedinUrl() == null || request.getLinkedinUrl().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("LinkedIn URL is required"));
            }

            // Generate analysis
            IntelligentCVAnalysisService.BaseCVAnalysisResponse analysis =
                    intelligentCVAnalysisService.generateIntelligentBaseCv(
                            request.getLinkedinUrl(),
                            request.getCurrentCTC(),
                            request.getCvFileNames()
                    );

            return ResponseEntity.ok(analysis);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Failed to generate base CV analysis: " + e.getMessage()));
        }
    }

    /**
     * Get role recommendations for user
     */
    @GetMapping("/role-recommendations/{profileId}")
    public ResponseEntity<?> getRoleRecommendations(@PathVariable Long profileId) {
        try {
            // In production, fetch profile from database
            // For now, return sample recommendations

            Map<String, Object> response = new HashMap<>();
            response.put("sweetSpotRoles", new Object[]{
                    new RoleRecommendation(
                            "Deputy General Manager - BTL",
                            "Lead BTL and events strategy for organization",
                            85,
                            new String[]{"Publicis", "WPP", "Shobiz"},
                            "18-28 LPA"
                    ),
                    new RoleRecommendation(
                            "Associate Vice President - Marketing Operations",
                            "Strategic role managing marketing operations",
                            83,
                            new String[]{"Swiggy", "Zepto", "Blinkit"},
                            "20-32 LPA"
                    )
            });

            response.put("adjacentRoles", new Object[]{
                    new RoleRecommendation(
                            "Regional Marketing Manager",
                            "Drive regional marketing strategy",
                            75,
                            new String[]{"Swiggy", "D2C Brands"},
                            "14-22 LPA"
                    )
            });

            response.put("rolesAvoid", new String[]{
                    "Pure Digital Marketing Manager",
                    "Performance Marketing Specialist",
                    "Brand Manager - CPG"
            });

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Failed to fetch role recommendations: " + e.getMessage()));
        }
    }

    /**
     * Parse uploaded CV file
     */
    @PostMapping("/parse")
    public ResponseEntity<?> parseCV(@RequestParam String fileName) {
        try {
            if (fileName == null || fileName.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("File name is required"));
            }

            // In production, parse the actual file
            Map<String, Object> response = new HashMap<>();
            response.put("fileName", fileName);
            response.put("content", "Parsed CV content");
            response.put("skills", new String[]{"BTL Strategy", "Event Management", "Vendor Management"});
            response.put("companies", new String[]{"Publicis", "WPP", "CupShup"});
            response.put("yearsOfExperience", 15);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Failed to parse CV: " + e.getMessage()));
        }
    }

    /**
     * Get market insights for roles
     */
    @GetMapping("/market-insights")
    public ResponseEntity<?> getMarketInsights() {
        try {
            Map<String, Object> insights = new HashMap<>();
            insights.put("demandLevel", "High - Excellent opportunities in BTL and operations marketing");
            insights.put("geographies", new String[]{"India (Tier 1)", "UAE"});
            insights.put("industryTrends", "Quick commerce and hyperlocal startups actively hiring");
            insights.put("salaryRanges", new HashMap<String, String>() {{
                put("Deputy GM", "18-28 LPA");
                put("AVP", "20-32 LPA");
                put("Senior Manager", "16-25 LPA");
            }});

            return ResponseEntity.ok(insights);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Failed to fetch market insights: " + e.getMessage()));
        }
    }

    // Inner classes
    public static class GenerateBaseCVRequest {
        private String linkedinUrl;
        private String currentCTC;
        private List<String> cvFileNames;

        public String getLinkedinUrl() { return linkedinUrl; }
        public void setLinkedinUrl(String linkedinUrl) { this.linkedinUrl = linkedinUrl; }

        public String getCurrentCTC() { return currentCTC; }
        public void setCurrentCTC(String currentCTC) { this.currentCTC = currentCTC; }

        public List<String> getCvFileNames() { return cvFileNames; }
        public void setCvFileNames(List<String> cvFileNames) { this.cvFileNames = cvFileNames; }
    }

    public static class RoleRecommendation {
        public String role;
        public String description;
        public int matchPercentage;
        public String[] targetCompanies;
        public String salaryRange;

        public RoleRecommendation(String role, String description, int matchPercentage,
                                 String[] targetCompanies, String salaryRange) {
            this.role = role;
            this.description = description;
            this.matchPercentage = matchPercentage;
            this.targetCompanies = targetCompanies;
            this.salaryRange = salaryRange;
        }
    }

    public static class ErrorResponse {
        public String error;

        public ErrorResponse(String error) {
            this.error = error;
        }
    }
}
